package com.kazemieh.vajehban.composeapp

import com.kazemieh.vajehban.common.model.StudyPack
import com.kazemieh.vajehban.storage.PackHeader
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.Signature
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.io.encoding.Base64

/** A loopback release host. The key and signed fixture are disposable. */
internal class StudyReleaseFixture : AutoCloseable {
    private data class Release(val manifest: ByteArray, val body: ByteArray, val path: String)

    private val signer = KeyPairGenerator.getInstance("EC").apply { initialize(256) }.generateKeyPair()
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    private val interrupt = AtomicBoolean(false)
    val offset = AtomicLong(-1)
    @Volatile private var release: Release? = null

    val url: String get() = "http://127.0.0.1:${server.address.port}"
    val publisherKey = Base64.encode(signer.public.encoded)

    init {
        server.createContext("/") { exchange ->
            try {
                val current = release
                when (exchange.requestURI.path) {
                    "/manifest.json" -> if (current == null) exchange.sendResponseHeaders(404, -1) else {
                        exchange.sendResponseHeaders(200, current.manifest.size.toLong())
                        exchange.responseBody.write(current.manifest)
                    }
                    current?.path -> {
                        checkNotNull(current)
                        val range = exchange.requestHeaders.getFirst("Range")
                        val start = range?.removePrefix("bytes=")?.removeSuffix("-")?.toInt() ?: 0
                        offset.set(start.toLong())
                        if (start > 0) {
                            exchange.responseHeaders.set("Content-Range",
                                "bytes $start-${current.body.lastIndex}/${current.body.size}")
                        }
                        exchange.sendResponseHeaders(if (start == 0) 200 else 206, (current.body.size - start).toLong())
                        val count = if (interrupt.getAndSet(false)) 8192 else current.body.size - start
                        exchange.responseBody.write(current.body, start, count.coerceAtMost(current.body.size - start))
                    }
                    else -> exchange.sendResponseHeaders(404, -1)
                }
            } finally {
                exchange.close()
            }
        }
        server.start()
    }

    fun publish(pack: StudyPack) {
        val body = Json.encodeToString(pack).encodeToByteArray()
        val hash = MessageDigest.getInstance("SHA-256").digest(body).toHexString()
        val header = PackHeader(pack.key, pack.version, 1, body.size.toLong(), hash)
        val signature = Signature.getInstance("SHA256withECDSA").run {
            initSign(signer.private)
            update(header.canonicalBytes())
            sign()
        }
        val manifest = buildJsonObject {
            put("key", header.key)
            put("version", header.version)
            put("minApp", header.minApp)
            put("bytes", header.bytes)
            put("sha256", header.sha256)
            put("signature", Base64.encode(signature))
        }.toString().encodeToByteArray()
        release = Release(manifest, body, "/$hash.json")
        offset.set(-1)
    }

    fun interruptNextDownload() {
        interrupt.set(true)
    }

    override fun close() {
        server.stop(0)
    }
}
