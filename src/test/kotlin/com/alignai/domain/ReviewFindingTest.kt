package com.alignai.domain

import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals

class ReviewFindingTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `deserializes from Claude JSON response shape`() {
        val raw = """
            {
              "file": "src/main/kotlin/Foo.kt",
              "line": 42,
              "severity": "warn",
              "rule": "no-null-throw",
              "message": "Throwing NullPointerException is forbidden",
              "suggestion": "throw IllegalStateException(...)"
            }
        """.trimIndent()
        val finding = json.decodeFromString(ReviewFinding.serializer(), raw)
        assertEquals("src/main/kotlin/Foo.kt", finding.file)
        assertEquals(42, finding.line)
        assertEquals(Severity.WARN, finding.severity)
        assertEquals("no-null-throw", finding.rule)
    }
}
