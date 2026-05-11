package com.alignai.core

import com.alignai.domain.RuleSet
import com.alignai.domain.Severity
import com.alignai.infra.ClaudeApiClient
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

class ReviewRunnerTest {
    private val ruleLoader: RuleLoader = mockk()
    private val apiClient: ClaudeApiClient = mockk()
    private val runner = ReviewRunner(
        ruleLoader = ruleLoader,
        apiClient = apiClient,
        promptBuilder = PromptBuilder()
    )

    @Test
    fun `returns findings parsed from API response`() {
        every { ruleLoader.loadFrom(any(), any()) } returns
            RuleSet("/p/CLAUDE.md", "- rules")
        every { apiClient.send(any(), any()) } returns """
            {"findings":[
              {"file":"Foo.kt","line":3,"severity":"error","rule":"r1","message":"bad","suggestion":"good"}
            ]}
        """.trimIndent()

        val result = runner.run(
            apiKey = "k", model = "claude-sonnet-4-6",
            projectRoot = "/p", filePath = "Foo.kt", code = "x"
        )

        assertEquals(1, result.size)
        assertEquals(Severity.ERROR, result[0].severity)
        assertEquals("good", result[0].suggestion)
        verify { apiClient.send("k", any()) }
    }

    @Test
    fun `returns empty list when API text is not valid JSON`() {
        every { ruleLoader.loadFrom(any(), any()) } returns RuleSet.EMPTY
        every { apiClient.send(any(), any()) } returns "not json"

        val result = runner.run(
            apiKey = "k", model = "x", projectRoot = "/p",
            filePath = "f", code = "c"
        )
        assertTrue(result.isEmpty())
    }
}
