package com.alignai.core

import com.alignai.domain.RuleSet
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class PromptBuilder {
    fun build(model: String, rules: RuleSet, filePath: String, code: String): String {
        val obj = buildJsonObject {
            put("model", model)
            put("max_tokens", 4096)
            put("system", buildSystemBlocks(rules))
            put("messages", buildMessages(filePath, code))
        }
        return obj.toString()
    }

    private fun buildSystemBlocks(rules: RuleSet): JsonArray = buildJsonArray {
        add(buildJsonObject {
            put("type", "text")
            put("text", INSTRUCTIONS)
        })
        if (!rules.isEmpty) {
            add(buildJsonObject {
                put("type", "text")
                put("text", "<project-rules src=\"${rules.sourcePath}\">\n${rules.content}\n</project-rules>")
                put("cache_control", buildJsonObject { put("type", "ephemeral") })
            })
        }
    }

    private fun buildMessages(filePath: String, code: String): JsonArray = buildJsonArray {
        add(buildJsonObject {
            put("role", "user")
            put("content", """
                Review the following file against the project rules.
                Return a JSON object: {"findings":[{"file","line","severity","rule","message","suggestion"}]}.
                Use severities "error", "warn", or "info". Output JSON only.

                File: $filePath
                ```
                $code
                ```
            """.trimIndent())
        })
    }

    private companion object {
        const val INSTRUCTIONS =
            "You are AlignAI, a strict code reviewer. Apply only the rules provided in <project-rules>. " +
            "If no rules apply, return an empty findings array. Always respond with valid JSON only."
    }
}
