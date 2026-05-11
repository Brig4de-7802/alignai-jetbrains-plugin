package com.alignai.domain

data class RuleSet(
    val sourcePath: String,
    val content: String
) {
    val isEmpty: Boolean get() = content.isBlank()

    companion object {
        val EMPTY = RuleSet(sourcePath = "", content = "")
    }
}
