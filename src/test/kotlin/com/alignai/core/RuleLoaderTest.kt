package com.alignai.core

import com.alignai.domain.RuleSet
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import java.nio.file.Files
import java.nio.file.Path

class RuleLoaderTest {
    @Test
    fun `loads CLAUDE_md from project root when present`(@TempDir tmp: Path) {
        val claudeMd = tmp.resolve("CLAUDE.md")
        Files.writeString(claudeMd, "# Rules\n- no nulls")

        val loaded = RuleLoader().loadFrom(tmp.toString())
        assertEquals(claudeMd.toString(), loaded.sourcePath)
        assertTrue(loaded.content.contains("no nulls"))
    }

    @Test
    fun `returns EMPTY when no rule file exists`(@TempDir tmp: Path) {
        val loaded = RuleLoader().loadFrom(tmp.toString())
        assertEquals(RuleSet.EMPTY, loaded)
    }
}
