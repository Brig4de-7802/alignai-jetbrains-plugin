package com.alignai.core

import com.alignai.domain.ReviewFinding
import com.alignai.infra.ClaudeApiClient
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

class ReviewRunner(
    private val ruleLoader: RuleLoader,
    private val apiClient: ClaudeApiClient,
    private val promptBuilder: PromptBuilder
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun run(
        apiKey: String,
        model: String,
        projectRoot: String,
        filePath: String,
        code: String,
        ruleOverride: String? = null
    ): List<ReviewFinding> {
        val rules = ruleLoader.loadFrom(projectRoot, ruleOverride)
        val body = promptBuilder.build(model, rules, filePath, code)
        val text = apiClient.send(apiKey, body)
        return parseFindings(text)
    }

    private fun parseFindings(text: String): List<ReviewFinding> = try {
        val root = json.parseToJsonElement(text.trim()).jsonObject
        val arr = root["findings"]?.jsonArray ?: return emptyList()
        arr.map { json.decodeFromJsonElement(ReviewFinding.serializer(), it) }
    } catch (e: SerializationException) {
        emptyList()
    } catch (e: IllegalArgumentException) {
        emptyList()
    }
}
