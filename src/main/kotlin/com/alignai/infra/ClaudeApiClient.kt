package com.alignai.infra

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class ClaudeApiClient(
    private val baseUrl: String = "https://api.anthropic.com/",
    private val http: OkHttpClient = defaultHttp()
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun send(apiKey: String, body: String): String {
        val req = Request.Builder()
            .url(baseUrl.trimEnd('/') + "/v1/messages")
            .post(body.toRequestBody(JSON_MEDIA))
            .header("x-api-key", apiKey)
            .header("anthropic-version", "2023-06-01")
            .header("anthropic-beta", "prompt-caching-2024-07-31")
            .header("content-type", "application/json")
            .build()

        http.newCall(req).execute().use { resp ->
            val text = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IOException("Anthropic API error ${resp.code}: $text")
            }
            val root = json.parseToJsonElement(text).jsonObject
            return root["content"]!!.jsonArray
                .first { it.jsonObject["type"]!!.jsonPrimitive.content == "text" }
                .jsonObject["text"]!!.jsonPrimitive.content
        }
    }

    private companion object {
        val JSON_MEDIA = "application/json".toMediaType()
        fun defaultHttp(): OkHttpClient = OkHttpClient.Builder()
            .callTimeout(60, TimeUnit.SECONDS)
            .build()
    }
}
