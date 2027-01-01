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
    private fun store(quota: Long = 1000000, content: (File) -> Boolean = { it.readText().startsWith("pack") }) =
        SignedPackStore(root, "de-fa.A1", 2, publisher.public, quota) { _, file -> content(file) }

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

    @Test fun removingPayloadsFreesSpaceAndKeepsThePublishedVersion() {
        val note = File(root, "notes").apply { writeText("یادداشت") }
        val storage = store()
        val installed = signed(2, "pack2")
        storage.install(installed) { "pack2".byteInputStream() }
        assertFailsWith<IOException> { storage.install(signed(3, "pack3")) { "pa".byteInputStream() } }
        assertEquals(7L, storage.payloadBytes())
        storage.clearPayloads()
        assertEquals(0L, storage.payloadBytes())
        assertNull(storage.active())
        assertEquals(2, storage.latestVersion())
        assertEquals("یادداشت", note.readText())
        storage.install(installed) { offset ->
            assertEquals(0L, offset)
            "pack2".byteInputStream()
        }
        assertEquals("pack2", storage.active()?.readText())
    }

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

    @Test fun cachedVersionCanBeReactivatedOrRepairedWithoutChangingReleaseIdentity() {
        val store = store()
        val original = signed(1, "pack1")
        val update = signed(2, "pack2")
        store.install(original) { "pack1".byteInputStream() }
        store.install(update) { "pack2".byteInputStream() }
        assertTrue(store.rollback())
        assertEquals(PackSelection.Activated, store.activateRetained(update.header))
        assertEquals(PackSelection.Active, store.activateRetained(update.header))
        store.active()!!.writeText("bad!!")
        assertEquals("pack1", store.active()?.readText())
        assertEquals(PackSelection.Missing, store.activateRetained(update.header))
        assertFailsWith<IllegalArgumentException> {
            store.install(signed(2, "packX")) { error("release identity changed") }
        }
        store.install(update) { "pack2".byteInputStream() }
        assertEquals("pack2", store.active()?.readText())
        assertTrue(store.canRollback())
    }

    @Test fun unreadableIndexRecoversTheLastAuthenticatedVersionAcrossRestart() {
        store().install(signed(1, "pack1")) { "pack1".byteInputStream() }
        store().install(signed(2, "pack2")) { "pack2".byteInputStream() }
        assertTrue(store().canRollback())
        File(root, "de-fa.A1/versions").writeBytes(byteArrayOf(0, 0))
        assertEquals("pack1", store().active()?.readText())
        assertFalse(store().canRollback())
        store().install(signed(3, "pack3")) { "pack3".byteInputStream() }
        assertEquals("pack3", store().active()?.readText())
        assertTrue(store().rollback())
        assertEquals("pack1", store().active()?.readText())
        assertFailsWith<IllegalArgumentException> {
            store().install(signed(2, "pack2")) { error("older than the retained update") }
        }
    }

    @Test fun oversizedResponseCannotActivateAndRetriesFromStart() {
        val store = store()
        store.install(signed(1, "pack1")) { "pack1".byteInputStream() }
        val next = signed(2, "pack2")
        assertFailsWith<IOException> { store.install(next) { "pack2trailing".byteInputStream() } }
        assertEquals("pack1", store.active()?.readText())
        store.install(next) { offset ->
            assertEquals(0L, offset)
            "pack2".byteInputStream()
        }
        assertEquals("pack2", store.active()?.readText())
    }

    @Test fun contentReadFailureFallsBackToPreviousVersion() {
        var unreadable = false
        val store = store { file ->
            val body = file.readText()
            if (unreadable && body == "pack2") throw IOException("I/O")
            body.startsWith("pack")
        }
        store.install(signed(1, "pack1")) { "pack1".byteInputStream() }
        store.install(signed(2, "pack2")) { "pack2".byteInputStream() }
        unreadable = true
        assertEquals("pack1", store.active()?.readText())
    }

    @Test fun supersededStagingReleasesQuotaAndRetainsRollback() {
        val store = store(quota = 16_000)
        val note = File(root, "notes").apply { writeText("یادداشت") }
        store.install(signed(1, "pack1")) { "pack1".byteInputStream() }

        val abandoned = "pack2" + "a".repeat(11_000)
        val previousAttempt = signed(2, abandoned)
        assertFailsWith<IOException> {
            store.install(previousAttempt) { abandoned.take(9_500).byteInputStream() }
        }
        val staged = File(root, "de-fa.A1/${previousAttempt.header.sha256}.part")
        assertEquals(9500L, staged.length())

        val fresh = "pack3" + "b".repeat(8_000)
        assertFailsWith<IllegalArgumentException> {
            store.install(signed(3, fresh, minApp = 3)) { error("unexpected fetch") }
        }
        assertEquals(9500L, staged.length())
        store.install(signed(3, fresh)) { offset ->
            assertEquals(0L, offset)
            fresh.byteInputStream()
        }
        assertFalse(staged.exists())
        assertEquals(fresh, store.active()?.readText())
        assertTrue(store.rollback())
        assertEquals("pack1", store.active()?.readText())
        assertEquals("یادداشت", note.readText())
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
