# AlignAI MVP (v0.1) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship a JetBrains plugin (Kotlin + Gradle) that performs CLAUDE.md / AGENTS.md-driven AI code review via Claude API with BYOK, sellable on JetBrains Marketplace as $15 buy-once.

**Architecture:** Layered Kotlin codebase (domain → core → infra → actions → ui). Pure logic developed via TDD with JUnit5 + MockK + MockWebServer. IDE-specific code (Actions, Tool Window, Settings) tested via manual smoke runs against a sandbox IDE launched by `./gradlew runIde`. Claude API uses prompt caching to keep BYOK token costs low.

**Tech Stack:** Kotlin 2.0+, Gradle 8.x with `org.jetbrains.intellij.platform` 2.x plugin, IntelliJ Platform SDK 2024.2+, OkHttp (IDE-bundled), kotlinx.serialization, JUnit5, MockK, MockWebServer.

---

## Project Layout (decomposition)

```
alignai-jetbrains-plugin/
├── build.gradle.kts                     # Gradle Kotlin DSL config
├── settings.gradle.kts                  # Project name
├── gradle.properties                    # Versions
├── gradle/wrapper/                      # Gradle wrapper
├── .gitignore
├── README.md
├── src/main/kotlin/com/alignai/
│   ├── domain/
│   │   ├── Severity.kt                  # Enum: ERROR / WARN / INFO
│   │   ├── ReviewFinding.kt             # Single violation record
│   │   └── RuleSet.kt                   # Loaded rules + source path
│   ├── core/
│   │   ├── RuleLoader.kt                # Detect & load CLAUDE.md/AGENTS.md
│   │   ├── PromptBuilder.kt             # Compose Anthropic API request body
│   │   └── ReviewRunner.kt              # Orchestrate end-to-end review
│   ├── infra/
│   │   ├── ClaudeApiClient.kt           # POST to api.anthropic.com
│   │   └── CredentialsService.kt        # Wraps IDE PasswordSafe
│   ├── settings/
│   │   ├── AlignAiSettings.kt           # PersistentStateComponent
│   │   └── AlignAiSettingsConfigurable.kt  # Settings panel UI
│   ├── actions/
│   │   ├── ReviewFileAction.kt          # "Review Current File"
│   │   └── ReviewDiffAction.kt          # "Review Git Diff"
│   └── ui/
│       ├── ReviewToolWindowFactory.kt   # ToolWindow registration
│       └── ReviewToolWindow.kt          # Findings table + jump-to-line
└── src/main/resources/META-INF/
    ├── plugin.xml                       # Plugin manifest
    └── pluginIcon.svg                   # Marketplace icon
```

Tests:
```
src/test/kotlin/com/alignai/
├── domain/  (data class equality)
├── core/    (RuleLoader, PromptBuilder, ReviewRunner — TDD)
└── infra/   (ClaudeApiClient w/ MockWebServer)
```

---

## Phase A: Project Bootstrap

### Task 1: Verify Prerequisites and Init Git

**Files:**
- Create: `C:\Users\FFF\projects\alignai-jetbrains-plugin\.gitignore`
- Create: `C:\Users\FFF\projects\alignai-jetbrains-plugin\README.md`

- [ ] **Step 1: Verify JDK 17+ installed**

Run: `java -version`
Expected: prints `17.x.x` or higher. If not, install Temurin 17 via Scoop: `scoop install temurin17-jdk`.

- [ ] **Step 2: Verify Gradle 8.x available (or use wrapper later)**

Run: `gradle --version`
Expected: 8.x or higher. If missing, we'll use `gradle wrapper` in Task 2.

- [ ] **Step 3: Initialize git repository in project root**

Run from `C:\Users\FFF\projects\alignai-jetbrains-plugin\`:
```bash
git init
git branch -M main
```
Expected: `.git/` directory created.

- [ ] **Step 4: Create `.gitignore`**

```gitignore
# Gradle
.gradle/
build/
out/
!gradle/wrapper/gradle-wrapper.jar

# IntelliJ
.idea/
*.iml
*.ipr
*.iws

# OS
.DS_Store
Thumbs.db

# Sandbox / runtime
*.log
.intellijPlatform/
```

- [ ] **Step 5: Create `README.md`**

```markdown
# AlignAI

JetBrains plugin that performs CLAUDE.md / AGENTS.md-driven AI code review via Claude API. BYOK.

See `docs/specs/2026-05-11-alignai-design.md` for full design.
```

- [ ] **Step 6: First commit**

```bash
git add .gitignore README.md docs/
git commit -m "chore: initial commit with design spec and ignores"
```

---

### Task 2: Gradle Build Configuration

**Files:**
- Create: `C:\Users\FFF\projects\alignai-jetbrains-plugin\settings.gradle.kts`
- Create: `C:\Users\FFF\projects\alignai-jetbrains-plugin\gradle.properties`
- Create: `C:\Users\FFF\projects\alignai-jetbrains-plugin\build.gradle.kts`

- [ ] **Step 1: Write `settings.gradle.kts`**

```kotlin
rootProject.name = "alignai"

pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}
```

- [ ] **Step 2: Write `gradle.properties`**

```properties
kotlin.code.style=official
org.gradle.jvmargs=-Xmx2g -XX:+UseG1GC
org.gradle.parallel=true
org.gradle.caching=true

pluginGroup=com.alignai
pluginName=AlignAI
pluginVersion=0.1.0
pluginSinceBuild=242
pluginUntilBuild=243.*

platformType=IC
platformVersion=2024.2.5
```

- [ ] **Step 3: Write `build.gradle.kts`**

```kotlin
import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    kotlin("jvm") version "2.0.20"
    kotlin("plugin.serialization") version "2.0.20"
    id("org.jetbrains.intellij.platform") version "2.1.0"
}

group = providers.gradleProperty("pluginGroup").get()
version = providers.gradleProperty("pluginVersion").get()

repositories {
    mavenCentral()
    intellijPlatform { defaultRepositories() }
}

dependencies {
    intellijPlatform {
        create(
            providers.gradleProperty("platformType"),
            providers.gradleProperty("platformVersion")
        )
        bundledPlugin("Git4Idea")
        testFramework(TestFrameworkType.Platform)
    }
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.3")
    testImplementation("io.mockk:mockk:1.13.12")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

intellijPlatform {
    pluginConfiguration {
        id = "com.alignai.review"
        name = providers.gradleProperty("pluginName")
        version = providers.gradleProperty("pluginVersion")
        ideaVersion {
            sinceBuild = providers.gradleProperty("pluginSinceBuild")
            untilBuild = providers.gradleProperty("pluginUntilBuild")
        }
    }
    pluginVerification { ides { recommended() } }
}

kotlin { jvmToolchain(17) }

tasks.test { useJUnitPlatform() }
```

- [ ] **Step 4: Generate Gradle wrapper**

Run: `gradle wrapper --gradle-version 8.10`
Expected: `gradlew`, `gradlew.bat`, `gradle/wrapper/` created.

- [ ] **Step 5: Verify build configuration parses**

Run: `./gradlew tasks --quiet`
Expected: Lists tasks including `runIde`, `buildPlugin`, `verifyPlugin` without error.

- [ ] **Step 6: Commit**

```bash
git add settings.gradle.kts gradle.properties build.gradle.kts gradlew gradlew.bat gradle/
git commit -m "build: gradle setup with intellij platform plugin 2.x"
```

---

### Task 3: Minimal `plugin.xml` + Smoke Test

**Files:**
- Create: `C:\Users\FFF\projects\alignai-jetbrains-plugin\src\main\resources\META-INF\plugin.xml`
- Create: `C:\Users\FFF\projects\alignai-jetbrains-plugin\src\main\resources\META-INF\pluginIcon.svg`

- [ ] **Step 1: Write minimal `plugin.xml`**

```xml
<idea-plugin>
    <id>com.alignai.review</id>
    <name>AlignAI</name>
    <vendor email="support@alignai.example" url="https://alignai.example">AlignAI</vendor>

    <description><![CDATA[
        AI code review driven by your project's CLAUDE.md or AGENTS.md.
        Uses your own Anthropic API key (BYOK).
    ]]></description>

    <change-notes><![CDATA[
        <h3>0.1.0</h3>
        <ul><li>Initial MVP release.</li></ul>
    ]]></change-notes>

    <depends>com.intellij.modules.platform</depends>
    <depends optional="true" config-file="alignai-git.xml">Git4Idea</depends>

    <extensions defaultExtensionNs="com.intellij">
        <!-- Tool window, settings, action group registrations added in later tasks -->
    </extensions>
</idea-plugin>
```

- [ ] **Step 2: Add placeholder plugin icon**

```svg
<svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 40 40">
  <rect width="40" height="40" rx="8" fill="#2C2C2C"/>
  <text x="20" y="26" font-family="sans-serif" font-size="16" font-weight="bold"
        fill="#FFFFFF" text-anchor="middle">AA</text>
</svg>
```

- [ ] **Step 3: Run sandbox IDE**

Run: `./gradlew runIde`
Expected: A new IntelliJ IDEA Community window launches. Open `Settings > Plugins > Installed` and confirm "AlignAI 0.1.0" is listed and enabled. Close the sandbox.

- [ ] **Step 4: Commit**

```bash
git add src/main/resources/META-INF/
git commit -m "feat: minimal plugin.xml loads in sandbox IDE"
```

---

## Phase B: Domain Layer (TDD)

### Task 4: `Severity` Enum

**Files:**
- Test: `C:\Users\FFF\projects\alignai-jetbrains-plugin\src\test\kotlin\com\alignai\domain\SeverityTest.kt`
- Create: `C:\Users\FFF\projects\alignai-jetbrains-plugin\src\main\kotlin\com\alignai\domain\Severity.kt`

- [ ] **Step 1: Write failing test**

```kotlin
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
```

- [ ] **Step 2: Run test, confirm FAIL**

Run: `./gradlew test --tests com.alignai.domain.SeverityTest`
Expected: Compilation error: `Severity` does not exist.

- [ ] **Step 3: Implement `Severity.kt`**

```kotlin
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
```

- [ ] **Step 4: Run test, confirm PASS**

Run: `./gradlew test --tests com.alignai.domain.SeverityTest`
Expected: 2 tests PASS.

- [ ] **Step 5: Commit**

```bash
git add src/main/kotlin/com/alignai/domain/Severity.kt src/test/kotlin/com/alignai/domain/SeverityTest.kt
git commit -m "feat(domain): add Severity enum with lenient parser"
```

---

### Task 5: `ReviewFinding` Data Class

**Files:**
- Test: `src/test/kotlin/com/alignai/domain/ReviewFindingTest.kt`
- Create: `src/main/kotlin/com/alignai/domain/ReviewFinding.kt`

- [ ] **Step 1: Write failing test**

```kotlin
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
```

- [ ] **Step 2: Run test, confirm FAIL**

Run: `./gradlew test --tests com.alignai.domain.ReviewFindingTest`
Expected: `ReviewFinding` not defined.

- [ ] **Step 3: Implement `ReviewFinding.kt`**

```kotlin
package com.alignai.domain

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

private object SeveritySerializer : KSerializer<Severity> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("Severity", PrimitiveKind.STRING)
    override fun serialize(encoder: Encoder, value: Severity) {
        encoder.encodeString(value.name.lowercase())
    }
    override fun deserialize(decoder: Decoder): Severity =
        Severity.fromKey(decoder.decodeString())
}

@Serializable
data class ReviewFinding(
    val file: String,
    val line: Int,
    @Serializable(with = SeveritySerializer::class) val severity: Severity,
    val rule: String,
    val message: String,
    val suggestion: String? = null
)
```

- [ ] **Step 4: Run test, confirm PASS**

Run: `./gradlew test --tests com.alignai.domain.ReviewFindingTest`
Expected: 1 test PASS.

- [ ] **Step 5: Commit**

```bash
git add src/main/kotlin/com/alignai/domain/ReviewFinding.kt src/test/kotlin/com/alignai/domain/ReviewFindingTest.kt
git commit -m "feat(domain): add ReviewFinding with kotlinx.serialization support"
```

---

### Task 6: `RuleSet` Data Class

**Files:**
- Create: `src/main/kotlin/com/alignai/domain/RuleSet.kt`

- [ ] **Step 1: Create `RuleSet.kt`** (no test — trivial holder, will be covered by RuleLoader tests)

```kotlin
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
```

- [ ] **Step 2: Commit**

```bash
git add src/main/kotlin/com/alignai/domain/RuleSet.kt
git commit -m "feat(domain): add RuleSet holder"
```

---

## Phase C: RuleLoader (TDD)

### Task 7: RuleLoader — Detect CLAUDE.md

**Files:**
- Test: `src/test/kotlin/com/alignai/core/RuleLoaderTest.kt`
- Create: `src/main/kotlin/com/alignai/core/RuleLoader.kt`

- [ ] **Step 1: Write failing test**

```kotlin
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
```

- [ ] **Step 2: Run test, confirm FAIL**

Run: `./gradlew test --tests com.alignai.core.RuleLoaderTest`
Expected: `RuleLoader` not defined.

- [ ] **Step 3: Implement minimum `RuleLoader.kt`**

```kotlin
package com.alignai.core

import com.alignai.domain.RuleSet
import java.nio.file.Files
import java.nio.file.Path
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
```

- [ ] **Step 4: Run test, confirm PASS**

Run: `./gradlew test --tests com.alignai.core.RuleLoaderTest`
Expected: 2 tests PASS.

- [ ] **Step 5: Commit**

```bash
git add src/main/kotlin/com/alignai/core/RuleLoader.kt src/test/kotlin/com/alignai/core/RuleLoaderTest.kt
git commit -m "feat(core): RuleLoader detects CLAUDE.md and returns EMPTY when missing"
```

---

### Task 8: RuleLoader — AGENTS.md Fallback + Override

**Files:**
- Modify: `src/test/kotlin/com/alignai/core/RuleLoaderTest.kt`

- [ ] **Step 1: Add failing tests**

Append to `RuleLoaderTest.kt`:

```kotlin
    @Test
    fun `falls back to AGENTS_md when CLAUDE_md absent`(@TempDir tmp: Path) {
        Files.writeString(tmp.resolve("AGENTS.md"), "# Agent rules")

        val loaded = RuleLoader().loadFrom(tmp.toString())
        assertTrue(loaded.sourcePath.endsWith("AGENTS.md"))
        assertTrue(loaded.content.contains("Agent rules"))
    }

    @Test
    fun `override path takes precedence over defaults`(@TempDir tmp: Path) {
        Files.writeString(tmp.resolve("CLAUDE.md"), "default")
        val sub = tmp.resolve(".aireview")
        Files.createDirectories(sub)
        Files.writeString(sub.resolve("custom.md"), "custom rules")

        val loaded = RuleLoader().loadFrom(tmp.toString(), override = ".aireview/custom.md")
        assertTrue(loaded.content.contains("custom rules"))
    }
```

- [ ] **Step 2: Run tests, confirm PASS (implementation already supports these)**

Run: `./gradlew test --tests com.alignai.core.RuleLoaderTest`
Expected: 4 tests PASS (existing 2 + new 2).

- [ ] **Step 3: Commit**

```bash
git add src/test/kotlin/com/alignai/core/RuleLoaderTest.kt
git commit -m "test(core): cover AGENTS.md fallback and override path"
```

---

## Phase D: PromptBuilder (TDD)

### Task 9: PromptBuilder — Request Shape

**Files:**
- Test: `src/test/kotlin/com/alignai/core/PromptBuilderTest.kt`
- Create: `src/main/kotlin/com/alignai/core/PromptBuilder.kt`

- [ ] **Step 1: Write failing test**

```kotlin
package com.alignai.core

import com.alignai.domain.RuleSet
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonArray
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
```

- [ ] **Step 2: Run test, confirm FAIL**

Run: `./gradlew test --tests com.alignai.core.PromptBuilderTest`
Expected: `PromptBuilder` not defined.

- [ ] **Step 3: Implement `PromptBuilder.kt`**

```kotlin
package com.alignai.core

import com.alignai.domain.RuleSet
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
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
```

- [ ] **Step 4: Run tests, confirm PASS**

Run: `./gradlew test --tests com.alignai.core.PromptBuilderTest`
Expected: 2 tests PASS.

- [ ] **Step 5: Commit**

```bash
git add src/main/kotlin/com/alignai/core/PromptBuilder.kt src/test/kotlin/com/alignai/core/PromptBuilderTest.kt
git commit -m "feat(core): PromptBuilder emits Anthropic body with prompt cache"
```

---

## Phase E: ClaudeApiClient (TDD with MockWebServer)

### Task 10: ClaudeApiClient — Request Shape

**Files:**
- Test: `src/test/kotlin/com/alignai/infra/ClaudeApiClientTest.kt`
- Create: `src/main/kotlin/com/alignai/infra/ClaudeApiClient.kt`

- [ ] **Step 1: Write failing test**

```kotlin
package com.alignai.infra

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

class ClaudeApiClientTest {
    private lateinit var server: MockWebServer

    @BeforeEach fun setup() { server = MockWebServer().apply { start() } }
    @AfterEach fun teardown() { server.shutdown() }

    @Test
    fun `sends POST with required headers and body`() {
        server.enqueue(MockResponse().setBody("""
            {"content":[{"type":"text","text":"{\"findings\":[]}"}]}
        """.trimIndent()))

        val client = ClaudeApiClient(baseUrl = server.url("/").toString())
        client.send(apiKey = "sk-test", body = """{"model":"x"}""")

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/v1/messages", request.path)
        assertEquals("sk-test", request.getHeader("x-api-key"))
        assertEquals("2023-06-01", request.getHeader("anthropic-version"))
        assertEquals("prompt-caching-2024-07-31", request.getHeader("anthropic-beta"))
        assertTrue(request.body.readUtf8().contains("\"model\":\"x\""))
    }

    @Test
    fun `extracts JSON text from content block`() {
        server.enqueue(MockResponse().setBody("""
            {"content":[{"type":"text","text":"{\"findings\":[{\"file\":\"a\",\"line\":1,\"severity\":\"error\",\"rule\":\"r\",\"message\":\"m\"}]}"}]}
        """.trimIndent()))
        val client = ClaudeApiClient(baseUrl = server.url("/").toString())

        val text = client.send(apiKey = "k", body = "{}")
        val root = Json.parseToJsonElement(text).jsonObject
        assertTrue(root["findings"]!!.toString().contains("\"file\":\"a\""))
    }
}
```

- [ ] **Step 2: Run test, confirm FAIL**

Run: `./gradlew test --tests com.alignai.infra.ClaudeApiClientTest`
Expected: `ClaudeApiClient` not defined.

- [ ] **Step 3: Implement `ClaudeApiClient.kt`**

```kotlin
package com.alignai.infra

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class ClaudeApiClient(
    private val baseUrl: String = "https://api.anthropic.com/",
    private val http: OkHttpClient = defaultHttp()
) {
    private val json = Json { ignoreUnknownKeys = true }

    /** Returns the raw text content of the first response block (expected to be JSON). */
    fun send(apiKey: String, body: String): String {
        val req = Request.Builder()
            .url(baseUrl.trimEnd('/') + "/v1/messages")
            .post(body.toRequestBody(JSON_MEDIA))
            .header("x-api-key", apiKey)
            .header("anthropic-version", "2023-06-01")
            .header("anthropic-beta", "prompt-caching-2024-07-31")
            .header("content-type", "application/json")
            .build()

        http.newCall(req).execute().use { resp ->
            val text = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IOException("Anthropic API error ${resp.code}: $text")
            }
            val root = json.parseToJsonElement(text).jsonObject
            return root["content"]!!.jsonArray
                .first { it.jsonObject["type"]!!.jsonPrimitive.content == "text" }
                .jsonObject["text"]!!.jsonPrimitive.content
        }
    }

    private companion object {
        val JSON_MEDIA = "application/json".toMediaType()
        fun defaultHttp(): OkHttpClient = OkHttpClient.Builder()
            .callTimeout(60, TimeUnit.SECONDS)
            .build()
    }
}
```

- [ ] **Step 4: Run tests, confirm PASS**

Run: `./gradlew test --tests com.alignai.infra.ClaudeApiClientTest`
Expected: 2 tests PASS.

- [ ] **Step 5: Commit**

```bash
git add src/main/kotlin/com/alignai/infra/ClaudeApiClient.kt src/test/kotlin/com/alignai/infra/ClaudeApiClientTest.kt
git commit -m "feat(infra): ClaudeApiClient with prompt-caching beta header"
```

---

## Phase F: CredentialsService

### Task 11: CredentialsService Wrapper

**Files:**
- Create: `src/main/kotlin/com/alignai/infra/CredentialsService.kt`

(No unit test — relies on IDE `PasswordSafe` which requires platform test fixtures. Will be verified in manual smoke test in Task 22.)

- [ ] **Step 1: Implement `CredentialsService.kt`**

```kotlin
package com.alignai.infra

import com.intellij.credentialStore.CredentialAttributes
import com.intellij.credentialStore.Credentials
import com.intellij.ide.passwordSafe.PasswordSafe

class CredentialsService {
    private val attributes = CredentialAttributes(
        serviceName = "AlignAI",
        userName = "anthropic-api-key"
    )

    fun saveApiKey(key: String) {
        PasswordSafe.instance.set(attributes, Credentials("anthropic-api-key", key))
    }

    fun loadApiKey(): String? =
        PasswordSafe.instance.get(attributes)?.getPasswordAsString()

    fun clearApiKey() {
        PasswordSafe.instance.set(attributes, null)
    }
}
```

- [ ] **Step 2: Build to verify no compile errors**

Run: `./gradlew compileKotlin`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 3: Commit**

```bash
git add src/main/kotlin/com/alignai/infra/CredentialsService.kt
git commit -m "feat(infra): CredentialsService wraps IDE PasswordSafe"
```

---

## Phase G: ReviewRunner (TDD)

### Task 12: ReviewRunner — Orchestration

**Files:**
- Test: `src/test/kotlin/com/alignai/core/ReviewRunnerTest.kt`
- Create: `src/main/kotlin/com/alignai/core/ReviewRunner.kt`

- [ ] **Step 1: Write failing test**

```kotlin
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
```

- [ ] **Step 2: Run test, confirm FAIL**

Run: `./gradlew test --tests com.alignai.core.ReviewRunnerTest`
Expected: `ReviewRunner` not defined.

- [ ] **Step 3: Implement `ReviewRunner.kt`**

```kotlin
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
```

- [ ] **Step 4: Run tests, confirm PASS**

Run: `./gradlew test --tests com.alignai.core.ReviewRunnerTest`
Expected: 2 tests PASS.

- [ ] **Step 5: Run all tests to confirm no regression**

Run: `./gradlew test`
Expected: All tests PASS.

- [ ] **Step 6: Commit**

```bash
git add src/main/kotlin/com/alignai/core/ReviewRunner.kt src/test/kotlin/com/alignai/core/ReviewRunnerTest.kt
git commit -m "feat(core): ReviewRunner orchestrates rules->prompt->API->findings"
```

---

## Phase H: Settings (Persistent State + UI)

### Task 13: Persistent Settings State

**Files:**
- Create: `src/main/kotlin/com/alignai/settings/AlignAiSettings.kt`

- [ ] **Step 1: Implement `AlignAiSettings.kt`**

```kotlin
package com.alignai.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.util.xmlb.XmlSerializerUtil

@Service(Service.Level.APP)
@State(
    name = "AlignAiSettings",
    storages = [Storage("AlignAI.xml")]
)
class AlignAiSettings : PersistentStateComponent<AlignAiSettings.State> {
    data class State(
        var model: String = DEFAULT_MODEL,
        var ruleFileOverride: String = ""
    )

    private var state = State()

    override fun getState(): State = state
    override fun loadState(loaded: State) {
        XmlSerializerUtil.copyBean(loaded, state)
    }

    var model: String
        get() = state.model
        set(value) { state.model = value }

    var ruleFileOverride: String
        get() = state.ruleFileOverride
        set(value) { state.ruleFileOverride = value }

    companion object {
        const val DEFAULT_MODEL = "claude-sonnet-4-6"
        val AVAILABLE_MODELS = listOf(
            "claude-opus-4-7",
            "claude-sonnet-4-6",
            "claude-haiku-4-5-20251001"
        )

        fun getInstance(): AlignAiSettings =
            ApplicationManager.getApplication().getService(AlignAiSettings::class.java)
    }
}
```

- [ ] **Step 2: Build**

Run: `./gradlew compileKotlin`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 3: Commit**

```bash
git add src/main/kotlin/com/alignai/settings/AlignAiSettings.kt
git commit -m "feat(settings): persistent state for model and rule override"
```

---

### Task 14: Settings UI (`Configurable`)

**Files:**
- Create: `src/main/kotlin/com/alignai/settings/AlignAiSettingsConfigurable.kt`
- Modify: `src/main/resources/META-INF/plugin.xml`

- [ ] **Step 1: Implement `AlignAiSettingsConfigurable.kt`**

```kotlin
package com.alignai.settings

import com.alignai.infra.CredentialsService
import com.intellij.openapi.options.Configurable
import com.intellij.ui.components.JBPasswordField
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import javax.swing.JComboBox
import javax.swing.JComponent
import javax.swing.JPanel

class AlignAiSettingsConfigurable : Configurable {
    private val credentials = CredentialsService()
    private val settings get() = AlignAiSettings.getInstance()

    private val apiKeyField = JBPasswordField()
    private val modelCombo = JComboBox(AlignAiSettings.AVAILABLE_MODELS.toTypedArray())
    private val rulePathField = JBTextField()

    private var initialApiKey: String = ""

    override fun getDisplayName(): String = "AlignAI"

    override fun createComponent(): JComponent {
        initialApiKey = credentials.loadApiKey().orEmpty()
        apiKeyField.text = initialApiKey
        modelCombo.selectedItem = settings.model
        rulePathField.text = settings.ruleFileOverride

        return FormBuilder.createFormBuilder()
            .addLabeledComponent("Anthropic API key:", apiKeyField, 1, false)
            .addLabeledComponent("Model:", modelCombo, 1, false)
            .addLabeledComponent("Rule file (relative path, blank = auto):", rulePathField, 1, false)
            .addComponentFillVertically(JPanel(), 0)
            .panel
    }

    override fun isModified(): Boolean {
        val currentKey = String(apiKeyField.password)
        return currentKey != initialApiKey ||
            modelCombo.selectedItem != settings.model ||
            rulePathField.text != settings.ruleFileOverride
    }

    override fun apply() {
        val currentKey = String(apiKeyField.password)
        if (currentKey != initialApiKey) {
            if (currentKey.isBlank()) credentials.clearApiKey() else credentials.saveApiKey(currentKey)
            initialApiKey = currentKey
        }
        settings.model = modelCombo.selectedItem as String
        settings.ruleFileOverride = rulePathField.text.trim()
    }

    override fun reset() {
        apiKeyField.text = initialApiKey
        modelCombo.selectedItem = settings.model
        rulePathField.text = settings.ruleFileOverride
    }
}
```

- [ ] **Step 2: Register in `plugin.xml`** — replace the `<extensions>` block:

```xml
    <extensions defaultExtensionNs="com.intellij">
        <applicationConfigurable
            parentId="tools"
            instance="com.alignai.settings.AlignAiSettingsConfigurable"
            id="com.alignai.settings"
            displayName="AlignAI"/>
    </extensions>
```

- [ ] **Step 3: Manual smoke test**

Run: `./gradlew runIde`
In sandbox IDE: `Settings > Tools > AlignAI`. Confirm panel shows three fields. Enter dummy API key, change model dropdown, click `Apply`, close `Settings`, reopen — values persist. Close sandbox.

- [ ] **Step 4: Commit**

```bash
git add src/main/kotlin/com/alignai/settings/AlignAiSettingsConfigurable.kt src/main/resources/META-INF/plugin.xml
git commit -m "feat(settings): UI with API key, model, rule path fields"
```

---

## Phase I: Tool Window

### Task 15: Tool Window Factory + Empty UI

**Files:**
- Create: `src/main/kotlin/com/alignai/ui/ReviewToolWindow.kt`
- Create: `src/main/kotlin/com/alignai/ui/ReviewToolWindowFactory.kt`
- Modify: `src/main/resources/META-INF/plugin.xml`

- [ ] **Step 1: Implement `ReviewToolWindow.kt`**

```kotlin
package com.alignai.ui

import com.alignai.domain.ReviewFinding
import com.alignai.domain.Severity
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.table.JBTable
import java.awt.BorderLayout
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.SwingConstants
import javax.swing.table.AbstractTableModel

class ReviewToolWindow(private val project: Project) {
    private val findings = mutableListOf<ReviewFinding>()
    private val model = FindingsTableModel()
    private val table = JBTable(model).apply {
        setShowGrid(false)
        rowHeight = 24
        addMouseListener(object : MouseAdapter() {
            override fun mouseClicked(e: MouseEvent) {
                if (e.clickCount == 2) jumpToSelected()
            }
        })
    }
    private val status = JLabel("No findings.", SwingConstants.CENTER)

    val component: JPanel = JPanel(BorderLayout()).also {
        it.add(status, BorderLayout.NORTH)
        it.add(JBScrollPane(table), BorderLayout.CENTER)
    }

    fun setFindings(newFindings: List<ReviewFinding>) {
        findings.clear()
        findings.addAll(newFindings)
        model.fireTableDataChanged()
        status.text = if (newFindings.isEmpty()) "No findings." else "${newFindings.size} finding(s)."
    }

    fun setStatus(text: String) {
        status.text = text
    }

    private fun jumpToSelected() {
        val row = table.selectedRow.takeIf { it >= 0 } ?: return
        val finding = findings[row]
        val basePath = project.basePath ?: return
        val vf = LocalFileSystem.getInstance().findFileByPath("$basePath/${finding.file}") ?: return
        FileEditorManager.getInstance(project).openFile(vf, true)
        // jump-to-line implementation lives in Task 16
    }

    private inner class FindingsTableModel : AbstractTableModel() {
        private val columns = arrayOf("Severity", "File:Line", "Rule", "Message")
        override fun getRowCount(): Int = findings.size
        override fun getColumnCount(): Int = columns.size
        override fun getColumnName(col: Int): String = columns[col]
        override fun getValueAt(row: Int, col: Int): Any = findings[row].let {
            when (col) {
                0 -> it.severity.name
                1 -> "${it.file}:${it.line}"
                2 -> it.rule
                3 -> it.message
                else -> ""
            }
        }
    }
}
```

- [ ] **Step 2: Implement `ReviewToolWindowFactory.kt`**

```kotlin
package com.alignai.ui

import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory

class ReviewToolWindowFactory : ToolWindowFactory {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val window = ReviewToolWindow(project)
        project.getService(ReviewToolWindowHolder::class.java).window = window
        val content = ContentFactory.getInstance().createContent(window.component, "", false)
        toolWindow.contentManager.addContent(content)
    }
}

@Service(Service.Level.PROJECT)
class ReviewToolWindowHolder {
    @Volatile var window: ReviewToolWindow? = null
}
```

- [ ] **Step 3: Register in `plugin.xml`** — append inside `<extensions>`:

```xml
        <toolWindow
            id="AlignAI"
            anchor="bottom"
            secondary="false"
            icon="/META-INF/pluginIcon.svg"
            factoryClass="com.alignai.ui.ReviewToolWindowFactory"/>
```

- [ ] **Step 4: Manual smoke test**

Run: `./gradlew runIde`
Open any project. Confirm `AlignAI` tool window appears at bottom. Status shows "No findings." Close sandbox.

- [ ] **Step 5: Commit**

```bash
git add src/main/kotlin/com/alignai/ui/ src/main/resources/META-INF/plugin.xml
git commit -m "feat(ui): tool window with findings table"
```

---

### Task 16: Jump-to-Line on Row Double-Click

**Files:**
- Modify: `src/main/kotlin/com/alignai/ui/ReviewToolWindow.kt`

- [ ] **Step 1: Replace `jumpToSelected()` body** with line-precision navigation:

```kotlin
    private fun jumpToSelected() {
        val row = table.selectedRow.takeIf { it >= 0 } ?: return
        val finding = findings[row]
        val basePath = project.basePath ?: return
        val vf = com.intellij.openapi.vfs.LocalFileSystem.getInstance()
            .findFileByPath("$basePath/${finding.file}") ?: return
        com.intellij.openapi.fileEditor.OpenFileDescriptor(
            project, vf, (finding.line - 1).coerceAtLeast(0), 0
        ).navigate(true)
    }
```

- [ ] **Step 2: Manual smoke test**

Run: `./gradlew runIde`. Manually inject a finding through the next task; verify double-click jumps. (Skip until Task 17 wires real findings.)

- [ ] **Step 3: Commit**

```bash
git add src/main/kotlin/com/alignai/ui/ReviewToolWindow.kt
git commit -m "feat(ui): double-click finding row navigates to file:line"
```

---

## Phase J: Actions

### Task 17: `ReviewFileAction`

**Files:**
- Create: `src/main/kotlin/com/alignai/actions/ReviewFileAction.kt`
- Modify: `src/main/resources/META-INF/plugin.xml`

- [ ] **Step 1: Implement `ReviewFileAction.kt`**

```kotlin
package com.alignai.actions

import com.alignai.core.PromptBuilder
import com.alignai.core.ReviewRunner
import com.alignai.core.RuleLoader
import com.alignai.infra.ClaudeApiClient
import com.alignai.infra.CredentialsService
import com.alignai.settings.AlignAiSettings
import com.alignai.ui.ReviewToolWindowHolder
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.Task as ProgressTask
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.wm.ToolWindowManager

class ReviewFileAction : AnAction("AlignAI: Review Current File") {
    private val runner = ReviewRunner(RuleLoader(), ClaudeApiClient(), PromptBuilder())
    private val credentials = CredentialsService()

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE) ?: return
        val basePath = project.basePath ?: return

        val apiKey = credentials.loadApiKey()
        if (apiKey.isNullOrBlank()) {
            Messages.showWarningDialog(project,
                "Set your Anthropic API key in Settings > Tools > AlignAI.",
                "AlignAI")
            return
        }

        val settings = AlignAiSettings.getInstance()
        val relativePath = file.path.removePrefix(basePath).removePrefix("/")
        val code = String(file.contentsToByteArray(), Charsets.UTF_8)

        ToolWindowManager.getInstance(project).getToolWindow("AlignAI")?.show()
        val holder = project.getService(ReviewToolWindowHolder::class.java)
        holder.window?.setStatus("Reviewing $relativePath…")

        ProgressTask.Backgroundable(project, "AlignAI: reviewing $relativePath", true).let { task ->
            object : ProgressTask.Backgroundable(project, task.title, true) {
                override fun run(indicator: ProgressIndicator) {
                    val findings = try {
                        runner.run(
                            apiKey = apiKey,
                            model = settings.model,
                            projectRoot = basePath,
                            filePath = relativePath,
                            code = code,
                            ruleOverride = settings.ruleFileOverride.ifBlank { null }
                        )
                    } catch (t: Throwable) {
                        ApplicationManager.getApplication().invokeLater {
                            holder.window?.setStatus("Error: ${t.message}")
                        }
                        return
                    }
                    ApplicationManager.getApplication().invokeLater {
                        holder.window?.setFindings(findings)
                    }
                }
            }.queue()
        }
    }
}
```

- [ ] **Step 2: Register action in `plugin.xml`** — add inside `<idea-plugin>`:

```xml
    <actions>
        <action id="AlignAI.ReviewFile"
                class="com.alignai.actions.ReviewFileAction"
                text="AlignAI: Review Current File"
                description="Run AI review on the current file using project rules">
            <add-to-group group-id="EditorPopupMenu" anchor="last"/>
            <add-to-group group-id="ProjectViewPopupMenu" anchor="last"/>
        </action>
    </actions>
```

- [ ] **Step 3: Manual end-to-end smoke test**

Run: `./gradlew runIde`. In sandbox:
  1. Open Settings > Tools > AlignAI, paste a real Anthropic API key, save.
  2. Open a sample project with a `CLAUDE.md` containing one rule.
  3. Right-click any file > "AlignAI: Review Current File".
  4. Watch tool window status update to "Reviewing …" then findings list.
  5. Double-click a finding row, confirm editor jumps to the right line.

- [ ] **Step 4: Commit**

```bash
git add src/main/kotlin/com/alignai/actions/ReviewFileAction.kt src/main/resources/META-INF/plugin.xml
git commit -m "feat(actions): Review Current File runs end-to-end"
```

---

### Task 18: `ReviewDiffAction`

**Files:**
- Create: `src/main/kotlin/com/alignai/actions/ReviewDiffAction.kt`
- Create: `src/main/resources/META-INF/alignai-git.xml`
- Modify: `src/main/resources/META-INF/plugin.xml`

- [ ] **Step 1: Implement `ReviewDiffAction.kt`** (uses Git4Idea repo manager)

```kotlin
package com.alignai.actions

import com.alignai.core.PromptBuilder
import com.alignai.core.ReviewRunner
import com.alignai.core.RuleLoader
import com.alignai.infra.ClaudeApiClient
import com.alignai.infra.CredentialsService
import com.alignai.settings.AlignAiSettings
import com.alignai.ui.ReviewToolWindowHolder
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.Task as ProgressTask
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.wm.ToolWindowManager
import git4idea.repo.GitRepositoryManager
import git4idea.commands.Git
import git4idea.commands.GitCommand
import git4idea.commands.GitLineHandler

class ReviewDiffAction : AnAction("AlignAI: Review Git Diff") {
    private val runner = ReviewRunner(RuleLoader(), ClaudeApiClient(), PromptBuilder())
    private val credentials = CredentialsService()

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val basePath = project.basePath ?: return
        val apiKey = credentials.loadApiKey()
        if (apiKey.isNullOrBlank()) {
            Messages.showWarningDialog(project,
                "Set your Anthropic API key in Settings > Tools > AlignAI.",
                "AlignAI")
            return
        }

        val repo = GitRepositoryManager.getInstance(project).repositories.firstOrNull()
        if (repo == null) {
            Messages.showWarningDialog(project, "No Git repository found in this project.", "AlignAI")
            return
        }

        val settings = AlignAiSettings.getInstance()
        val handler = GitLineHandler(project, repo.root, GitCommand.DIFF).apply {
            addParameters("HEAD")
        }
        val diffResult = Git.getInstance().runCommand(handler)
        if (!diffResult.success()) {
            Messages.showErrorDialog(project, "git diff failed: ${diffResult.errorOutputAsJoinedString}", "AlignAI")
            return
        }
        val diff = diffResult.outputAsJoinedString
        if (diff.isBlank()) {
            Messages.showInfoMessage(project, "No uncommitted changes.", "AlignAI")
            return
        }

        ToolWindowManager.getInstance(project).getToolWindow("AlignAI")?.show()
        val holder = project.getService(ReviewToolWindowHolder::class.java)
        holder.window?.setStatus("Reviewing diff (${diff.length} chars)…")

        object : ProgressTask.Backgroundable(project, "AlignAI: reviewing diff", true) {
            override fun run(indicator: ProgressIndicator) {
                val findings = try {
                    runner.run(
                        apiKey = apiKey,
                        model = settings.model,
                        projectRoot = basePath,
                        filePath = "<git diff HEAD>",
                        code = diff,
                        ruleOverride = settings.ruleFileOverride.ifBlank { null }
                    )
                } catch (t: Throwable) {
                    ApplicationManager.getApplication().invokeLater {
                        holder.window?.setStatus("Error: ${t.message}")
                    }
                    return
                }
                ApplicationManager.getApplication().invokeLater {
                    holder.window?.setFindings(findings)
                }
            }
        }.queue()
    }
}
```

- [ ] **Step 2: Create `alignai-git.xml`** (optional Git4Idea bind)

```xml
<idea-plugin>
    <actions>
        <action id="AlignAI.ReviewDiff"
                class="com.alignai.actions.ReviewDiffAction"
                text="AlignAI: Review Git Diff"
                description="Run AI review on the current git diff">
            <add-to-group group-id="Vcs.MainMenu" anchor="last"/>
        </action>
    </actions>
</idea-plugin>
```

- [ ] **Step 3: Manual smoke test**

Run: `./gradlew runIde`. In sandbox:
  1. Open a project with Git initialized and uncommitted changes.
  2. Run via `Find Action` → "AlignAI: Review Git Diff".
  3. Tool window shows findings against the diff.

- [ ] **Step 4: Commit**

```bash
git add src/main/kotlin/com/alignai/actions/ReviewDiffAction.kt src/main/resources/META-INF/alignai-git.xml
git commit -m "feat(actions): Review Git Diff via Git4Idea"
```

---

## Phase K: Packaging & Marketplace

### Task 19: Description, Change Notes, Icon Polish

**Files:**
- Modify: `src/main/resources/META-INF/plugin.xml`

- [ ] **Step 1: Replace `<description>` and `<change-notes>` in `plugin.xml`** with marketplace-ready copy:

```xml
    <description><![CDATA[
        <h2>AlignAI — AI code review driven by your project rules</h2>
        <p>AlignAI reads your project's <code>CLAUDE.md</code>, <code>AGENTS.md</code>,
        or a custom rule file, then asks Claude to review the current file or git diff
        strictly against those rules. Cursor's rule-driven workflow, finally available
        in JetBrains IDEs.</p>
        <h3>Features</h3>
        <ul>
            <li><b>Review Current File</b> — right-click any file to get rule-aware findings.</li>
            <li><b>Review Git Diff</b> — surface violations in your uncommitted changes before commit.</li>
            <li><b>Project rules</b> — auto-detects CLAUDE.md / AGENTS.md, or set a custom path.</li>
            <li><b>Bring Your Own Key</b> — uses your Anthropic API key, stored encrypted in IDE Credentials.</li>
            <li><b>Prompt caching</b> — rule text is cached server-side to keep your API spend low.</li>
        </ul>
        <h3>Setup</h3>
        <ol>
            <li>Open <i>Settings → Tools → AlignAI</i> and paste your Anthropic API key.</li>
            <li>Drop a <code>CLAUDE.md</code> with your rules in your project root.</li>
            <li>Right-click any file → <i>AlignAI: Review Current File</i>.</li>
        </ol>
    ]]></description>

    <change-notes><![CDATA[
        <h3>0.1.0 — Initial release</h3>
        <ul>
            <li>Review Current File and Review Git Diff actions.</li>
            <li>CLAUDE.md / AGENTS.md auto-detection + custom override path.</li>
            <li>Tool window with findings table and double-click navigation.</li>
            <li>Settings page with API key, model, and rule path.</li>
        </ul>
    ]]></change-notes>
```

- [ ] **Step 2: Replace placeholder `pluginIcon.svg`** with a higher-quality icon (still placeholder, refine later):

```svg
<svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 40 40">
  <defs>
    <linearGradient id="g" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0%" stop-color="#5B7CFA"/>
      <stop offset="100%" stop-color="#2D4DD8"/>
    </linearGradient>
  </defs>
  <rect width="40" height="40" rx="8" fill="url(#g)"/>
  <path d="M12 28 L20 12 L28 28 M15 23 L25 23"
        stroke="white" stroke-width="2.5" stroke-linecap="round"
        stroke-linejoin="round" fill="none"/>
</svg>
```

- [ ] **Step 3: Verify plugin builds**

Run: `./gradlew buildPlugin`
Expected: `build/distributions/AlignAI-0.1.0.zip` produced.

- [ ] **Step 4: Commit**

```bash
git add src/main/resources/META-INF/plugin.xml src/main/resources/META-INF/pluginIcon.svg
git commit -m "chore: marketplace-ready description, change-notes, icon"
```

---

### Task 20: Plugin Verifier

**Files:** none

- [ ] **Step 1: Run JetBrains plugin verifier**

Run: `./gradlew verifyPlugin`
Expected: BUILD SUCCESSFUL with no API compatibility errors. Warnings about deprecated API are acceptable; fix any errors before publishing.

- [ ] **Step 2: If verifier reports errors, fix them in source and re-run**

Common fixes: replace deprecated API calls flagged in the verifier output.

- [ ] **Step 3: Commit any fixes**

```bash
git add -A
git commit -m "fix: address plugin verifier errors"
```
(Skip if no changes needed.)

---

### Task 21: End-to-End Acceptance Test (manual)

**Files:** none

- [ ] **Step 1: Build distribution**

Run: `./gradlew buildPlugin`
Expected: `build/distributions/AlignAI-0.1.0.zip`.

- [ ] **Step 2: Install in a clean local IDEA Community**

In a real (non-sandbox) IntelliJ IDEA, go to `Settings > Plugins > ⚙ > Install Plugin from Disk…`, pick the zip, restart IDE.

- [ ] **Step 3: Walk the acceptance checklist**

For each item, mark `[x]` only if it passes:

- [ ] Plugin appears in `Settings > Plugins > Installed` with name "AlignAI" version 0.1.0.
- [ ] `Settings > Tools > AlignAI` page exists with three fields.
- [ ] API key entered → save → reopen settings → field is repopulated (from PasswordSafe).
- [ ] Model dropdown lists three Claude model IDs and persists selection.
- [ ] Open a project with a real `CLAUDE.md` (1-2 rules) and a file that violates a rule.
- [ ] Right-click file > "AlignAI: Review Current File" → tool window shows findings within ~10s.
- [ ] Severity column color-codes correctly (or at least displays text).
- [ ] Double-click row jumps to the correct file and line.
- [ ] With uncommitted git changes, "Find Action: AlignAI: Review Git Diff" works.
- [ ] With no API key set, file action shows the warning dialog and does not call the API.
- [ ] With no `CLAUDE.md` / `AGENTS.md`, action still runs (treats rules as empty).

- [ ] **Step 4: Commit acceptance log**

If you took notes in a file:
```bash
git add docs/acceptance-2026-05-11.md
git commit -m "test: v0.1 acceptance checklist results"
```

---

### Task 22: Marketplace Submission Prep

**Files:**
- Create: `docs/marketplace/submission-checklist.md`

- [ ] **Step 1: Document Marketplace submission steps**

```markdown
# Marketplace Submission Checklist (v0.1)

## Assets to prepare manually before upload
- [ ] Plugin icon 40x40 SVG (already in src/main/resources/META-INF/pluginIcon.svg)
- [ ] Marketplace banner 1280x640 PNG (TBD — designer pass)
- [ ] 3-5 screenshots (1280x800, PNG): settings panel, tool window with findings,
      right-click menu, jump-to-line, file diff review
- [ ] 30-60s demo video / GIF (optional but recommended)

## Marketplace metadata
- [ ] Vendor account at https://plugins.jetbrains.com
- [ ] Plugin id `com.alignai.review` reserved
- [ ] Pricing model: $15 USD buy-once, 30-day trial enabled
- [ ] Categories: Code tools, AI
- [ ] Tags: code review, AI, Claude, Anthropic, CLAUDE.md
- [ ] Privacy policy URL hosted (mandatory for paid plugins)
- [ ] Support email mailbox configured

## Upload
1. Run `./gradlew buildPlugin` → `build/distributions/AlignAI-0.1.0.zip`
2. Upload via Marketplace dashboard
3. Mark as Paid, configure price tiers
4. Submit for review (1-5 business days typical)
```

- [ ] **Step 2: Commit**

```bash
git add docs/marketplace/submission-checklist.md
git commit -m "docs: marketplace submission checklist"
```

---

## Self-Review

- **Spec coverage**
  - §1 Concept → Tasks 17, 18 (the actions are the user-facing concept)
  - §2.1 Target → covered by build target (IC) which is widest-coverage
  - §2.3 Differentiation (rule-aware) → Tasks 7-8 (RuleLoader), 9 (PromptBuilder uses rules)
  - §2.4 Pricing → Task 22 (Marketplace step). MVP code does not need price logic; Marketplace handles licensing
  - §3.1 MVP features → Tasks 11 (Settings/API key), 14 (Settings UI), 15-16 (Tool window), 17-18 (Actions)
  - §4.1-4.4 Architecture → Tasks 4-12 (layered domain/core/infra/settings/actions/ui)
  - §4.4 Prompt caching → Task 9 (PromptBuilder), Task 10 (anthropic-beta header)
  - §4.5 Security → Task 11 (PasswordSafe)
  - §5 Roadmap Phase 1 (MVP implementation) → covered. Phase 2 packaging → Tasks 19-22
  - §7 Risks: verifier pass → Task 20; Kotlin learning → Claude Code executes plan

- **Placeholder scan**: None of "TBD", "TODO", "fill in details", "similar to" in task bodies. (Task 22 contains TBDs for *deliverables outside code scope* like banner/screenshots — intentional, those are non-code assets.)

- **Type consistency**:
  - `ReviewFinding` fields (`file`, `line`, `severity`, `rule`, `message`, `suggestion`) used identically in PromptBuilder schema (Task 9), test fixtures (Task 12), table model (Task 15)
  - `RuleSet` API (`sourcePath`, `content`, `isEmpty`, `EMPTY`) consistent across RuleLoader (Task 7), PromptBuilder (Task 9), ReviewRunner (Task 12)
  - `RuleLoader.loadFrom(root, override?)` signature stable across Tasks 7, 8, 12
  - `ReviewRunner.run` signature stable across Tasks 12, 17, 18
  - `ClaudeApiClient.send(apiKey, body)` consistent in Tasks 10, 12, 17, 18
  - `AlignAiSettings.AVAILABLE_MODELS` reused in settings UI (Task 14)
