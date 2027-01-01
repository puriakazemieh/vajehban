package com.kazemieh.vajehban.server

import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.longOrNull
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.time.Instant
import java.util.Base64
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal data class VerifiedAccount(val issuer: String, val subject: String, val scopes: Set<String>)

internal fun interface SessionVerifier {
    suspend fun verify(token: String): VerifiedAccount?
}

internal val upstreamHttp: HttpClient = HttpClient.newBuilder()
    .connectTimeout(Duration.ofSeconds(4))
    .followRedirects(HttpClient.Redirect.NEVER)
    .build()

internal suspend fun sendUpstream(request: HttpRequest): HttpResponse<String> =
    suspendCancellableCoroutine { continuation ->
        val response = upstreamHttp.sendAsync(request, HttpResponse.BodyHandlers.ofString())
        continuation.invokeOnCancellation { response.cancel(true) }
        response.whenComplete { result, error ->
            if (error == null) continuation.resume(result)
            else continuation.resumeWithException(error)
        }
    }

internal fun configuredSessionVerifier(): SessionVerifier? {
    val endpoint = System.getenv("VAJEHBAN_TOKEN_INTROSPECTION_URL")?.takeIf(String::isNotBlank) ?: return null
    val issuer = System.getenv("VAJEHBAN_TOKEN_ISSUER")?.takeIf(String::isNotBlank) ?: return null
    val audience = System.getenv("VAJEHBAN_TOKEN_AUDIENCE")?.takeIf(String::isNotBlank) ?: return null
    val clientId = System.getenv("VAJEHBAN_INTROSPECTION_CLIENT_ID")?.takeIf(String::isNotBlank) ?: return null
    val clientSecret = System.getenv("VAJEHBAN_INTROSPECTION_CLIENT_SECRET")?.takeIf(String::isNotBlank) ?: return null
    val uri = URI.create(endpoint)
    require(uri.scheme == "https" && uri.host != null && uri.userInfo == null && uri.fragment == null)
    val basic = Base64.getEncoder().encodeToString("${form(clientId)}:${form(clientSecret)}".encodeToByteArray())
    return SessionVerifier { token ->
        val body = "token=${form(token)}&token_type_hint=access_token"
        val response = sendUpstream(HttpRequest.newBuilder(uri)
            .header("Authorization", "Basic $basic")
            .header("Content-Type", "application/x-www-form-urlencoded")
            .timeout(Duration.ofSeconds(7))
            .POST(HttpRequest.BodyPublishers.ofString(body)).build())
        if (response.statusCode() == 200 && response.body().length <= 16_384)
            parseVerifiedAccount(response.body(), issuer, audience, Instant.now().epochSecond) else null
    }
}

internal fun parseVerifiedAccount(value: String, issuer: String, audience: String, now: Long): VerifiedAccount? {
    val claims = Json.parseToJsonElement(value) as? JsonObject ?: return null
    val active = claims["active"] as? JsonPrimitive ?: return null
    val expires = claims["exp"] as? JsonPrimitive ?: return null
    if (active.isString || active.booleanOrNull != true || expires.isString ||
        (expires.longOrNull ?: return null) <= now || claims.string("iss") != issuer) return null
    val matchesAudience = when (val aud = claims["aud"]) {
        is JsonPrimitive -> aud.isString && aud.content == audience
        is JsonArray -> aud.any { it is JsonPrimitive && it.isString && it.content == audience }
        else -> false
    }
    val subject = claims.string("sub")?.takeIf { it.isNotBlank() && it.length <= 512 } ?: return null
    if (!matchesAudience) return null
    return VerifiedAccount(issuer, subject, claims.string("scope").orEmpty().split(' ').filter(String::isNotBlank).toSet())
}

internal fun JsonObject.string(name: String): String? =
    (get(name) as? JsonPrimitive)?.takeIf { it.isString }?.content

private fun form(value: String) = URLEncoder.encode(value, Charsets.UTF_8)
