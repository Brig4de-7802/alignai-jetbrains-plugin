package com.alignai.core

import com.alignai.domain.RuleSet
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

class PromptBuilderTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `builds Anthropic message body with cache_control on rules`() {
        val rules = RuleSet(sourcePath = "/p/CLAUDE.md", content = "- no nulls")
        val body = PromptBuilder().build(
            model = "claude-sonnet-4-6",
            rules = rules,
            filePath = "src/Foo.kt",
            code = "fun x() = null"
        )
        val root = json.parseToJsonElement(body).jsonObject

        assertEquals("claude-sonnet-4-6", root["model"]!!.jsonPrimitive.content)

        val systemBlocks = root["system"]!!.jsonArray
        assertTrue(systemBlocks.size >= 2, "expects instructions + cached rules")
        val cachedBlock = systemBlocks.first { (it as JsonObject)["text"]!!.jsonPrimitive.content.contains("no nulls") }
        val cacheControl = (cachedBlock as JsonObject)["cache_control"]!!.jsonObject
        assertEquals("ephemeral", cacheControl["type"]!!.jsonPrimitive.content)

        val userMessage = root["messages"]!!.jsonArray[0].jsonObject
        assertEquals("user", userMessage["role"]!!.jsonPrimitive.content)
        assertTrue(userMessage["content"]!!.jsonPrimitive.content.contains("src/Foo.kt"))
    }

    @Test
    fun `omits cached rules block when ruleset is empty`() {
        val body = PromptBuilder().build(
            model = "claude-haiku-4-5-20251001",
            rules = RuleSet.EMPTY,
            filePath = "x",
            code = "y"
        )
        val systemBlocks = json.parseToJsonElement(body).jsonObject["system"]!!.jsonArray
        assertTrue(systemBlocks.none { (it as JsonObject).containsKey("cache_control") })
    }
}
