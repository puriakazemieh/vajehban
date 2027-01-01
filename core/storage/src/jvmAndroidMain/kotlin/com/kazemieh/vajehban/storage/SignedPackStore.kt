package com.kazemieh.vajehban.storage

import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest
import java.security.PublicKey
import java.security.Signature
import java.util.Locale

/** Schema 1 carries an uncompressed, self-contained de-fa payload. */
data class PackHeader(val key: String, val version: Int, val minApp: Int, val bytes: Long, val sha256: String) {
    init {
        require(key.matches(Regex("de-fa[.][A-Za-z0-9_-]{1,64}")))
        require(version > 0 && minApp > 0 && bytes > 0 && sha256.matches(Regex("[0-9a-f]{64}")))
    }

    fun canonicalBytes() = "1\nde-fa\n$key\n$version\n$minApp\n$bytes\n$bytes\n$sha256\n".encodeToByteArray()
}

data class SignedHeader(val header: PackHeader, val signature: ByteArray)

/** Blocking I/O. Use one instance per pack in private storage, from a worker thread.
 * The publisher key comes from the application, never from the download.
 */
class SignedPackStore(
    root: File,
    private val key: String,
    private val appVersion: Int,
    private val publisher: PublicKey,
    private val quota: Long,
    private val checkContent: (PackHeader, File) -> Boolean,
) {
    private val dir = File(root, key)
    private val index = File(dir, "versions")
    init {
        require(key.matches(Regex("de-fa[.][A-Za-z0-9_-]{1,64}")) && quota > 0)
        if (!dir.isDirectory && !dir.mkdirs()) throw IOException("pack directory unavailable")
    }

    private fun file(h: PackHeader) = File(dir, h.sha256)
    private fun trusted(s: SignedHeader): Boolean = try {
        s.header.key == key && s.header.minApp <= appVersion && Signature.getInstance("SHA256withECDSA").run {
            initVerify(publisher)
            update(s.header.canonicalBytes())
            verify(s.signature)
        }
    } catch (_: java.security.GeneralSecurityException) {
        false
    }

    private fun valid(h: PackHeader, f: File): Boolean {
        if (!f.isFile || f.length() != h.bytes) return false
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            f.inputStream().buffered().use { input ->
                val buffer = ByteArray(65536)
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    digest.update(buffer, 0, n)
                }
            }
            digest.digest().joinToString("") { "%02x".format(Locale.ROOT, it) } == h.sha256 && checkContent(h, f)
        } catch (_: IOException) {
            false
        }
    }

    private fun versions(): List<SignedHeader> {
        if (!index.exists()) return emptyList()
        return DataInputStream(index.inputStream().buffered()).use { input ->
            List(input.readInt().also { require(it in 1..2) }) {
                val h = PackHeader(key, input.readInt(), input.readInt(), input.readLong(), input.readUTF())
                SignedHeader(h, ByteArray(input.readUnsignedShort()).also { input.readFully(it) })
            }.filter(::trusted)
        }
    }

    private fun switch(next: List<SignedHeader>) {
        val tmp = File(dir, "versions.tmp")
        tmp.outputStream().use { stream ->
            val out = DataOutputStream(stream)
            out.writeInt(next.size)
            for ((h, signature) in next) {
                out.writeInt(h.version)
                out.writeInt(h.minApp)
                out.writeLong(h.bytes)
                out.writeUTF(h.sha256)
                out.writeShort(signature.size)
                out.write(signature)
            }
            out.flush()
            stream.fd.sync()
        }
        if (!tmp.renameTo(index)) throw IOException("could not publish pack index")
    }

    @Synchronized
    fun active(): File? = versions().firstOrNull { valid(it.header, file(it.header)) }?.let { file(it.header) }

    @Synchronized
    fun rollback(): Boolean {
        val old = versions()
        val previous = old.getOrNull(1) ?: return false
        if (!valid(previous.header, file(previous.header))) return false
        switch(old.reversed())
        return true
    }

    private fun discardSupersededStaging(keepHash: String) {
        val files = dir.listFiles() ?: throw IOException("cannot inspect staging files")
        val stagingName = Regex("[0-9a-f]{64}[.]part")
        for (entry in files) {
            if (entry.isFile && entry.name != "$keepHash.part" && stagingName.matches(entry.name)) {
                if (!entry.delete()) throw IOException("cannot remove superseded staging file")
            }
        }
    }

    /** open(offset) must return the remaining bytes starting at offset, or throw. */
    @Synchronized
    fun install(manifest: SignedHeader, open: (Long) -> InputStream) {
        val signed = manifest.copy(signature = manifest.signature.copyOf())
        require(signed.signature.size in 1..65535 && trusted(signed))
        val h = signed.header
        val old = versions()
        require(h.version > (old.firstOrNull()?.header?.version ?: 0))
        discardSupersededStaging(h.sha256)
        val keep = old.firstOrNull { valid(it.header, file(it.header)) }
        val part = File(dir, h.sha256 + ".part")
        val target = file(h)
        if (!valid(h, target)) {
            if (part.length() > h.bytes && !part.delete()) throw IOException("invalid staging file")
            val remaining = h.bytes - part.length()
            val used = dir.listFiles()?.sumOf { it.length() } ?: throw IOException("cannot inspect quota")
            if (remaining > minOf(quota - used, dir.usableSpace) - 4096L) throw IOException("pack quota exceeded")
            if (remaining > 0) open(part.length()).use { source ->
                part.outputStreamForAppend().use { sink ->
                    val buffer = ByteArray(65536)
                    var left = remaining
                    while (left > 0) {
                        val count = source.read(buffer, 0, minOf(left, buffer.size.toLong()).toInt())
                        if (count <= 0) throw IOException("interrupted pack")
                        sink.write(buffer, 0, count)
                        left -= count
                    }
                    if (source.read() >= 0) {
                        // Discard the staging bytes once the response exceeds the signed length.
                        sink.channel.truncate(0)
                        throw IOException("pack is larger than its manifest")
                    }
                    sink.fd.sync()
                }
            }
            if (!valid(h, part)) {
                part.delete()
                throw IOException("invalid pack")
            }
            if (!part.renameTo(target)) throw IOException("could not finalize pack")
        }
        switch(listOfNotNull(signed, keep))
        old.map { it.header }.filter { it.sha256 != keep?.header?.sha256 && it.sha256 != h.sha256 }
            .forEach { file(it).delete() }
    }

    private fun File.outputStreamForAppend() = java.io.FileOutputStream(this, true)
}
