package com.alignai.domain

enum class Severity {
    ERROR, WARN, INFO;

    companion object {
        fun fromKey(key: String): Severity = when (key.lowercase().trim()) {
            "error" -> ERROR
            "warn", "warning" -> WARN
            else -> INFO
        }
    }
}
