package com.kazemieh.vajehban.server

import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ApplicationTest {
    @Test
    fun storiesDoNotSharePersonalVocabulary() = testApplication {
        application { vajehbanModule() }
        suspend fun story(word: String) = client.post("/api/v1/ai/respond") {
            contentType(ContentType.Application.Json)
            setBody("""{"mode":"story","level":"A2","prompt":"story","contextWords":["$word"]}""")
        }.bodyAsText()
        assertTrue("Nordlicht" in story("Nordlicht"))
        val next = story("Reise")
        assertTrue("Reise" in next && "Nordlicht" !in next)
    }


    @Test
    fun healthAndAiAndSyncAndOtaEndpointsWork() = testApplication {
        application { vajehbanModule() }

        val health = client.get("/health")
        assertEquals(HttpStatusCode.OK, health.status)
        assertTrue(health.bodyAsText().contains("vajehban-server"))

        val aiFirst = client.post("/api/v1/ai/respond") {
            contentType(ContentType.Application.Json)
            setBody("""{"mode":"roleplay","level":"A2","prompt":"Guten Tag, ich habe einen Termin."}""")
        }
        assertEquals(HttpStatusCode.OK, aiFirst.status)
        assertTrue(aiFirst.bodyAsText().contains("Reisepass"))

        val aiCached = client.post("/api/v1/ai/respond") {
            contentType(ContentType.Application.Json)
            setBody("""{"mode":"roleplay","level":"A2","prompt":"Guten Tag, ich habe einen Termin."}""")
        }
        assertTrue(aiCached.bodyAsText().contains("\"cached\":true"))

        val syncPush = client.post("/api/v1/sync/push") {
            contentType(ContentType.Application.Json)
            setBody("""{"userId":"u1","clientTimestamp":1000,"wordCount":15,"payloadJson":"{}"}""")
        }
        assertEquals(HttpStatusCode.OK, syncPush.status)

        val syncPull = client.get("/api/v1/sync/pull/u1")
        assertEquals(HttpStatusCode.OK, syncPull.status)

        val ota = client.get("/api/v1/ota/manifest")
        assertEquals(HttpStatusCode.OK, ota.status)
        assertTrue(ota.bodyAsText().contains("kaikki.org"))
    }
}
