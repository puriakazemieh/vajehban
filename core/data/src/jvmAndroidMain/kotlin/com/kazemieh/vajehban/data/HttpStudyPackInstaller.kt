package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyPack
import com.kazemieh.vajehban.domain.repository.StudyPackResult
import com.kazemieh.vajehban.domain.usecase.validateStudyPack
import com.kazemieh.vajehban.storage.PackHeader
import com.kazemieh.vajehban.storage.PackSelection
import com.kazemieh.vajehban.storage.SignedHeader
import com.kazemieh.vajehban.storage.SignedPackStore
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FilterInputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI
import java.security.KeyFactory
import java.security.PublicKey
import java.security.spec.X509EncodedKeySpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.koin.dsl.module
import kotlin.io.encoding.Base64

private const val MAX_MANIFEST_BYTES = 16 * 1024
private const val PACK_QUOTA_BYTES = 64L * 1024L * 1024L

@Serializable
private data class ReleaseManifest(
    val key: String,
    val version: Int,
    val minApp: Int,
    val bytes: Long,
    val sha256: String,
    val signature: String,
) {
    fun signed() = SignedHeader(PackHeader(key, version, minApp, bytes, sha256), Base64.decode(signature))
}

fun studyPackUpdateModule(root: File, releaseRoot: String, publisherKey: String, appVersion: Int) = runCatching {
    val key = KeyFactory.getInstance("EC")
        .generatePublic(X509EncodedKeySpec(Base64.decode(publisherKey.trim())))
    val installer = HttpStudyPackInstaller(root, releaseRoot, key, appVersion)
    module { single<StudyPackInstaller> { installer } }
}.getOrNull()

internal class HttpStudyPackInstaller(
    private val root: File,
    releaseRoot: String,
    private val publisher: PublicKey,
    private val appVersion: Int,
    private val quota: Long = PACK_QUOTA_BYTES,
) : StudyPackInstaller {
    private val base = URI(releaseRoot.trimEnd('/') + "/").also {
        require(it.userInfo == null && it.query == null && it.fragment == null && it.host != null)
        require(it.scheme == "https" || it.scheme == "http" && it.host == "127.0.0.1")
    }
    private var storeForKey: Pair<String, SignedPackStore>? = null

    private fun store(bundled: StudyPack): SignedPackStore {
        storeForKey?.takeIf { it.first == bundled.key }?.let { return it.second }
        return SignedPackStore(root, bundled.key, appVersion, publisher, quota) { header, file ->
            runCatching {
                val pack = Json.decodeFromString<StudyPack>(file.readText())
                validateCandidate(pack, bundled, header)
            }.isSuccess
        }.also { storeForKey = bundled.key to it }
    }

    private fun validateCandidate(pack: StudyPack, bundled: StudyPack, header: PackHeader) {
        require(pack.version == header.version && pack.version > bundled.version && pack.key == bundled.key)
        validateStudyPack(pack)
        val bundledResources = bundled.units.flatMap { it.resources }.toSet()
        val units = pack.units.associateBy { it.id }
        for (original in bundled.units) {
            val candidate = requireNotNull(units[original.id])
            require(candidate.level == original.level && candidate.resources.containsAll(original.resources))
            val lessons = candidate.lessons.associateBy { it.id }
            require(original.lessons.all { lessons[it.id]?.level == it.level })
        }
        require(pack.units.all { it.resources.all(bundledResources::contains) })
    }

    override suspend fun installed(bundled: StudyPack): InstalledStudyPack? = withContext(Dispatchers.IO) {
        val storage = store(bundled)
        val active = storage.active() ?: return@withContext null
        InstalledStudyPack(Json.decodeFromString(active.readText()), storage.canRollback())
    }

    override suspend fun rollback(bundled: StudyPack) = withContext(Dispatchers.IO) {
        store(bundled).rollback()
    }

    override suspend fun storedBytes(bundled: StudyPack) = withContext(Dispatchers.IO) {
        store(bundled).payloadBytes()
    }

    override suspend fun clearDownloads(bundled: StudyPack) = withContext(Dispatchers.IO) {
        store(bundled).clearPayloads()
    }

    override suspend fun download(bundled: StudyPack): StudyPackResult = withContext(Dispatchers.IO) {
        val signed = readManifest()
        val storage = store(bundled)
        require(storage.accepts(signed))
        val header = signed.header
        if (header.version <= bundled.version || header.version < storage.latestVersion()) {
            return@withContext StudyPackResult.UpToDate
        }
        when (storage.activateRetained(header)) {
            PackSelection.Active -> return@withContext StudyPackResult.UpToDate
            PackSelection.Activated -> return@withContext StudyPackResult.Installed
            PackSelection.Missing -> Unit
        }
        storage.install(signed) { offset -> openPayload(header, offset) }
        StudyPackResult.Installed
    }

    private fun readManifest(): SignedHeader {
        val connection = open("manifest.json")
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) throw IOException("study manifest unavailable")
            connection.inputStream.use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(4096)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    if (output.size() + count > MAX_MANIFEST_BYTES) throw IOException("study manifest too large")
                    output.write(buffer, 0, count)
                }
                return Json.decodeFromString<ReleaseManifest>(output.toString("UTF-8")).signed()
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun openPayload(header: PackHeader, offset: Long): InputStream {
        val connection = open("${header.sha256}.json")
        try {
            if (offset > 0) connection.setRequestProperty("Range", "bytes=$offset-")
            val status = connection.responseCode
            val expectedRange = "bytes $offset-${header.bytes - 1}/${header.bytes}"
            val validResponse = if (offset == 0L) {
                status == HttpURLConnection.HTTP_OK
            } else {
                status == HttpURLConnection.HTTP_PARTIAL && connection.getHeaderField("Content-Range") == expectedRange
            }
            if (!validResponse) throw IOException("study payload returned an unexpected range")
            return object : FilterInputStream(connection.inputStream) {
                override fun close() {
                    try {
                        super.close()
                    } finally {
                        connection.disconnect()
                    }
                }
            }
        } catch (failure: Exception) {
            connection.disconnect()
            throw failure
        }
    }

    private fun open(name: String) = (base.resolve(name).toURL().openConnection() as HttpURLConnection).apply {
        instanceFollowRedirects = false
        connectTimeout = 5_000
        readTimeout = 15_000
        useCaches = false
        setRequestProperty("Accept-Encoding", "identity")
    }
}
