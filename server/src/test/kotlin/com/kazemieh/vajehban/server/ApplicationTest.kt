package com.kazemieh.vajehban.server

import io.ktor.client.request.bearerAuth
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import java.nio.file.Files
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ApplicationTest {
    private val anna = VerifiedAccount("issuer", "anna", setOf("sync", "coach"))
    private val reza = VerifiedAccount("issuer", "reza", setOf("sync"))
    private val verifier = SessionVerifier { token -> when (token) {
        "test-anna" -> anna
        "test-reza" -> reza
        else -> null
    } }

    @Test
    fun unconfiguredRoutesDoNotMintSessionsOrAcceptSnapshots() = testApplication {
        application { vajehbanModule(null, null) }
        assertEquals(HttpStatusCode.OK, client.get("/health").status)
        assertEquals(HttpStatusCode.ServiceUnavailable, client.post("/api/v1/auth/login").status)
        assertEquals(HttpStatusCode.ServiceUnavailable, client.get("/api/v1/auth/session").status)
        assertEquals(HttpStatusCode.ServiceUnavailable, client.post("/api/v1/sync/push").status)
        assertEquals(HttpStatusCode.ServiceUnavailable, client.get("/api/v1/ota/manifest").status)
    }

    @Test
    fun syncRequiresOwnershipAndRejectsStaleUpdates() = testApplication {
        val directory = Files.createTempDirectory("vajehban-sync-test")
        try {
            application { vajehbanModule(verifier, SnapshotStore(directory)) }
            suspend fun push(token: String?, owner: String, revision: Long) = client.post("/api/v1/sync/push") {
                token?.let { bearerAuth(it) }
                contentType(ContentType.Application.Json)
                setBody("""{"userId":"$owner","clientTimestamp":1000,"wordCount":1,"payloadJson":"[{}]","expectedRevision":$revision}""")
            }
            assertEquals(HttpStatusCode.Unauthorized, push(null, "anna", 0).status)
            assertEquals(HttpStatusCode.Forbidden, push("test-reza", "anna", 0).status)
            assertEquals(HttpStatusCode.OK, push("test-anna", "anna", 0).status)
            assertEquals(HttpStatusCode.Conflict, push("test-anna", "anna", 0).status)
            val restored = SnapshotStore(directory).read(anna)
            assertEquals(1L, restored.revision)
            assertEquals("[{}]", restored.snapshot?.payloadJson)
            assertEquals(HttpStatusCode.Forbidden, client.get("/api/v1/sync/pull/anna") {
                bearerAuth("test-reza")
            }.status)
            assertEquals(HttpStatusCode.OK, client.get("/api/v1/sync/pull/anna") {
                bearerAuth("test-anna")
            }.status)
            assertEquals(HttpStatusCode.OK, client.delete("/api/v1/sync/snapshot") {
                bearerAuth("test-anna")
                header(HttpHeaders.IfMatch, "\"1\"")
            }.status)
            assertEquals(HttpStatusCode.Conflict, push("test-anna", "anna", 1).status)
            assertNull(SnapshotStore(directory).read(anna).snapshot)
            assertEquals(2L, SnapshotStore(directory).read(anna).revision)
        } finally {
            directory.toFile().deleteRecursively()
        }
    }

    @Test
    fun coachNeedsConsentAndScopeBeforeCallingProvider() = testApplication {
        val calls = mutableListOf<String>()
        application {
            vajehbanModule(verifier, null, CoachProvider { _, input ->
                calls += input.prompt
                CoachResult.Answer(AiPromptResponse("Jeden Tag üben.", "هر روز تمرین کن."))
            })
        }
        suspend fun prompt(token: String, consent: Boolean) = client.post("/api/v1/ai/respond") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody("""{"mode":"roleplay","prompt":"Test","consent":$consent}""")
        }
        assertEquals(HttpStatusCode.BadRequest, prompt("test-anna", false).status)
        assertEquals(HttpStatusCode.Forbidden, prompt("test-reza", true).status)
        assertTrue(calls.isEmpty())
        assertEquals(HttpStatusCode.OK, prompt("test-anna", true).status)
        assertEquals(listOf("Test"), calls)
    }

    @Test
    fun localFallbackNeverCachesLearnerText() = testApplication {
        application { vajehbanModule(null, null) }
        suspend fun story(word: String) = client.post("/api/v1/ai/respond") {
            contentType(ContentType.Application.Json)
            setBody("""{"mode":"story","prompt":"story","contextWords":["$word"]}""")
        }.bodyAsText()
        assertTrue("Nordlicht" in story("Nordlicht"))
        val next = story("Reise")
        assertTrue("Reise" in next && "Nordlicht" !in next)
        assertFalse("\"cached\":true" in story("Reise"))
    }

    @Test
    fun introspectionChecksIssuerAudienceAndExpiry() {
        val response = """{"active":true,"iss":"https://identity.test","sub":"test-user","aud":["app"],"exp":500,"scope":"sync coach"}"""
        assertEquals(setOf("sync", "coach"), assertNotNull(parseVerifiedAccount(response, "https://identity.test", "app", 100)).scopes)
        assertNull(parseVerifiedAccount(response, "https://identity.test", "other", 100))
        assertNull(parseVerifiedAccount(response, "https://identity.test", "app", 500))
        assertNull(parseVerifiedAccount(response.replace("\"active\":true", "\"active\":false"), "https://identity.test", "app", 100))
    }

    @Test
    fun quotaRollsOverAndUpstreamRequestOmitsIdentity() {
        var day = LocalDate.parse("2026-12-30")
        val quota = DailyCoachQuota(1) { day }
        assertTrue(quota.take(anna))
        assertFalse(quota.take(anna))
        assertTrue(quota.take(reza))
        day = day.plusDays(1)
        assertTrue(quota.take(anna))
        val body = coachBody("test-model", AiPromptRequest("story", prompt = "Test", consent = true))
        assertTrue("\"store\":false" in body)
        assertFalse("consent" in body)
        assertFalse("test-anna" in body)
    }
}
