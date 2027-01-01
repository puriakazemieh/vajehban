package com.kazemieh.vajehban.storage

import java.io.File
import java.io.IOException
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.Signature
import java.util.Locale
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class SignedPackStoreTest {
    private val publisher = KeyPairGenerator.getInstance("EC").apply { initialize(256) }.generateKeyPair()
    private val root = createTempDirectory().toFile()
    private fun store(quota: Long = 1000000) =
        SignedPackStore(root, "de-fa.A1", 2, publisher.public, quota) { _, f -> f.readText().startsWith("pack") }

    private fun signed(version: Int, body: String, minApp: Int = 1): SignedHeader {
        val hash = MessageDigest.getInstance("SHA-256").digest(body.toByteArray())
            .joinToString("") { "%02x".format(Locale.ROOT, it) }
        val header = PackHeader("de-fa.A1", version, minApp, body.toByteArray().size.toLong(), hash)
        val signature = Signature.getInstance("SHA256withECDSA").run {
            initSign(publisher.private)
            update(header.canonicalBytes())
            sign()
        }
        return SignedHeader(header, signature)
    }

    @AfterTest fun cleanup() { root.deleteRecursively() }

    @Test fun resumeAcrossRestartAndRollBack() {
        val user = File(root, "notes").apply { writeText("خصوصی") }
        store().install(signed(1, "pack1")) { "pack1".byteInputStream() }
        val next = signed(2, "pack2")
        assertFailsWith<IOException> { store().install(next) { "pa".byteInputStream() } }
        assertEquals("pack1", store().active()?.readText())
        store().install(next) { offset ->
            assertEquals(2L, offset)
            "ck2".byteInputStream()
        }
        assertEquals("pack2", store().active()?.readText())
        assertTrue(store().rollback())
        assertEquals("pack1", store().active()?.readText())
        assertTrue(store().rollback())
        store().active()!!.writeText("wrong")
        assertEquals("pack1", store().active()?.readText())
        assertEquals("خصوصی", user.readText())
    }

    @Test fun quotaIntegrityAndCompatibilityKeepLastVersion() {
        store().install(signed(1, "pack1")) { "pack1".byteInputStream() }
        val next = signed(2, "pack2")
        assertFailsWith<IOException> { store(100).install(next) { error("unexpected fetch") } }
        assertFailsWith<IllegalArgumentException> {
            store().install(next.copy(header = next.header.copy(version = 3))) { error("unexpected fetch") }
        }
        assertFailsWith<IllegalArgumentException> {
            store().install(signed(2, "pack2", 3)) { error("unexpected fetch") }
        }
        assertFailsWith<IOException> { store().install(next) { "wrong".byteInputStream() } }
        assertFailsWith<IOException> { store().install(signed(2, "wrong")) { "wrong".byteInputStream() } }
        assertEquals("pack1", store().active()?.readText())
        assertFalse(store().rollback())
    }
}
