package com.kazemieh.vajehban.server

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import java.security.MessageDigest
import java.util.HexFormat

/** Single-process store on a private local filesystem. Revisions survive deletes and restarts. */
internal class SnapshotStore(private val directory: Path) {
    @Serializable
    data class Record(val revision: Long, val updatedAt: Long, val snapshot: SyncSnapshotDto?)

    @Synchronized
    fun read(account: VerifiedAccount): Record {
        val file = directory.resolve(fileName(account))
        if (Files.notExists(file)) return Record(0, 0, null)
        return Json.decodeFromString(Files.readString(file))
    }

    @Synchronized
    fun compareAndSet(account: VerifiedAccount, revision: Long, snapshot: SyncSnapshotDto?): Record? {
        val current = read(account)
        if (current.revision != revision) return null
        val next = Record(current.revision + 1, System.currentTimeMillis(), snapshot)
        Files.createDirectories(directory)
        val temp = Files.createTempFile(directory, "snapshot-", ".tmp")
        try {
            val content = ByteBuffer.wrap(Json.encodeToString(next).encodeToByteArray())
            FileChannel.open(temp, StandardOpenOption.WRITE).use { file ->
                while (content.hasRemaining()) file.write(content)
                file.force(true)
            }
            Files.move(temp, directory.resolve(fileName(account)), StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING)
            return next
        } finally {
            Files.deleteIfExists(temp)
        }
    }

    private fun fileName(account: VerifiedAccount): String {
        val bytes = "${account.issuer.length}:${account.issuer}${account.subject}".encodeToByteArray()
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)) + ".json"
    }
}
