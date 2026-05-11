package com.alignai.domain

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals

class SeverityTest {
    @Test
    fun `parses lowercase keys from API response`() {
        assertEquals(Severity.ERROR, Severity.fromKey("error"))
        assertEquals(Severity.WARN, Severity.fromKey("warn"))
        assertEquals(Severity.INFO, Severity.fromKey("info"))
    }

    @Test
    fun `unknown key defaults to INFO`() {
        assertEquals(Severity.INFO, Severity.fromKey("nope"))
    }
}
