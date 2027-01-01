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

enum class PackSelection { Active, Activated, Missing }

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
    private val recoveryIndex = File(dir, "versions.backup")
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

    private fun readIndex(file: File): List<SignedHeader> = try {
        DataInputStream(file.inputStream().buffered()).use { input ->
            val entries = List(input.readInt().also { require(it in 1..2) }) {
                val h = PackHeader(key, input.readInt(), input.readInt(), input.readLong(), input.readUTF())
                SignedHeader(h, ByteArray(input.readUnsignedShort()).also { input.readFully(it) })
            }
            if (input.read() == -1 && entries.all(::trusted)) entries else emptyList()
        }
    } catch (_: IOException) {
        emptyList()
    } catch (_: IllegalArgumentException) {
        emptyList()
    }

    private fun versions(): List<SignedHeader> = readIndex(index).ifEmpty { readIndex(recoveryIndex) }

    private fun writeIndex(target: File, entries: List<SignedHeader>) {
        val tmp = File(dir, "${target.name}.tmp")
        tmp.outputStream().use { stream ->
            val out = DataOutputStream(stream)
            out.writeInt(entries.size)
            for ((h, signature) in entries) {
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
        if (!tmp.renameTo(target)) throw IOException("could not publish pack index")
    }

    private fun switch(next: List<SignedHeader>) {
        val current = readIndex(index)
        if (current.isNotEmpty()) writeIndex(recoveryIndex, current)
        writeIndex(index, next)
    }

    fun accepts(header: SignedHeader): Boolean = header.signature.size in 1..65535 && trusted(header)

    @Synchronized
    fun latestVersion(): Int = versions().maxOfOrNull { it.header.version } ?: 0

    @Synchronized
    fun activateRetained(header: PackHeader): PackSelection {
        val old = versions()
        val retained = old.firstOrNull { it.header == header && valid(header, file(header)) }
            ?: return PackSelection.Missing
        if (old.first() == retained) return PackSelection.Active
        switch(listOf(retained) + old.filterNot { it == retained })
        return PackSelection.Activated
    }

    @Synchronized
    fun active(): File? = versions().firstOrNull { valid(it.header, file(it.header)) }?.let { file(it.header) }

    @Synchronized
    fun canRollback(): Boolean = versions().let { candidates ->
        candidates.size == 2 && candidates.all { valid(it.header, file(it.header)) }
    }

    @Synchronized
    fun rollback(): Boolean {
        val old = versions()
        val previous = old.getOrNull(1) ?: return false
        if (!old.all { valid(it.header, file(it.header)) }) return false
        switch(old.reversed())
        return true
    }

    @Synchronized
    fun payloadBytes(): Long = payloadFiles().sumOf { it.length() }

    @Synchronized
    fun clearPayloads() {
        for (file in payloadFiles()) {
            if (!file.delete()) throw IOException("cannot remove stored pack payload")
        }
    }

    private fun payloadFiles(): List<File> {
        val files = dir.listFiles() ?: throw IOException("cannot inspect pack storage")
        val payloadName = Regex("[0-9a-f]{64}([.]part)?")
        return files.filter { it.isFile && payloadName.matches(it.name) }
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
        require(accepts(signed))
        val h = signed.header
        val old = versions()
        val latest = old.maxByOrNull { it.header.version }?.header
        require(latest == null || h.version > latest.version || h == latest && !valid(h, file(h)))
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
