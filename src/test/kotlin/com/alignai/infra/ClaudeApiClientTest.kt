package com.alignai.infra

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

class ClaudeApiClientTest {
    private lateinit var server: MockWebServer

    @BeforeEach fun setup() { server = MockWebServer().apply { start() } }
    @AfterEach fun teardown() { server.shutdown() }

    @Test
    fun `sends POST with required headers and body`() {
        server.enqueue(MockResponse().setBody("""
            {"content":[{"type":"text","text":"{\"findings\":[]}"}]}
        """.trimIndent()))

        val client = ClaudeApiClient(baseUrl = server.url("/").toString())
        client.send(apiKey = "sk-test", body = """{"model":"x"}""")

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/v1/messages", request.path)
        assertEquals("sk-test", request.getHeader("x-api-key"))
        assertEquals("2023-06-01", request.getHeader("anthropic-version"))
        assertEquals("prompt-caching-2024-07-31", request.getHeader("anthropic-beta"))
        assertTrue(request.body.readUtf8().contains("\"model\":\"x\""))
    }

    @Test
    fun `extracts JSON text from content block`() {
        server.enqueue(MockResponse().setBody("""
            {"content":[{"type":"text","text":"{\"findings\":[{\"file\":\"a\",\"line\":1,\"severity\":\"error\",\"rule\":\"r\",\"message\":\"m\"}]}"}]}
        """.trimIndent()))
        val client = ClaudeApiClient(baseUrl = server.url("/").toString())

        val text = client.send(apiKey = "k", body = "{}")
        val root = Json.parseToJsonElement(text).jsonObject
        assertTrue(root["findings"]!!.toString().contains("\"file\":\"a\""))
    }
}
