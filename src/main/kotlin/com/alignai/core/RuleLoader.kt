package com.alignai.core

import com.alignai.domain.RuleSet
import java.nio.file.Files
import java.nio.file.Paths

class RuleLoader(
    private val candidates: List<String> = DEFAULT_CANDIDATES
) {
    fun loadFrom(projectRoot: String, override: String? = null): RuleSet {
        val root = Paths.get(projectRoot)
        val searchPaths = if (override != null) listOf(root.resolve(override)) else candidates.map(root::resolve)
        for (p in searchPaths) {
            if (Files.isRegularFile(p)) {
                return RuleSet(sourcePath = p.toString(), content = Files.readString(p))
            }
        }
        return RuleSet.EMPTY
    }

    companion object {
        val DEFAULT_CANDIDATES = listOf("CLAUDE.md", "AGENTS.md", ".aireview/rules.md")
    }
}
