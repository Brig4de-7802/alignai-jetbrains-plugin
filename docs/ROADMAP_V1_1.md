# AlignAI v1.1+ Roadmap

Captured during MVP wrap-up. Priorities for the next minor version, based on:
- Concerns surfaced during Task 17/18 implementation
- Standard "what users will ask for first" assumptions
- Cost / time-to-ship per item

## v1.1 candidates (3-7 days each, no architectural change)

### 1. Apply suggestion button
The findings table already contains a `suggestion` field from Claude. Currently it's just displayed as text. Add an "Apply" button or context-menu entry that:
- Locates the original line via the existing jump-to-line code
- Replaces (or inserts above) with the suggested code
- Marks the finding as resolved in the table

**Why**: Closes the loop. Users seeing a finding can act on it without copy-paste.

### 2. Inline gutter warnings
Show severity-colored icons in the editor gutter at flagged lines, with hover tooltips showing the rule + message. Mirrors how SonarLint surfaces findings.

**Why**: Discoverability. Users who don't keep the tool window open still see warnings.

### 3. Custom prompt template
Read `.aireview/prompt.md` (optional, overrides the built-in instructions block). Lets teams customize tone, severity thresholds, and special formatting requirements.

**Why**: Power users will ask for this within the first month.

### 4. Restore Git4Idea-native diff
v0.1 falls back to `ProcessBuilder("git", "diff", "HEAD")` because of a classpath issue with `git4idea.repo.GitRepositoryManager`. Investigate adding the right `bundledModule(...)` reference in `build.gradle.kts` to use the IDE's native Git API for repo discovery, branch context, and conflict detection.

**Why**: More reliable on Windows where `git` may not be on PATH outside Git Bash. Also enables review against specific branches (not just HEAD).

### 5. Stop / cancel running review
Long reviews on large files can hit 30-60s of Anthropic latency. Add a Cancel button on the progress indicator that aborts the in-flight HTTP request.

**Why**: Common request, low effort with OkHttp's `Call.cancel()`.

## v1.2 candidates (1-2 weeks each)

### 6. Local LLM support (Ollama, LM Studio)
Make the API client provider-pluggable. Default remains Anthropic, but allow swapping to a localhost LLM for users who can't / won't use cloud.

**Why**: Enterprise customers, privacy-conscious solo devs.

### 7. Multi-file review
"Review all files changed in this commit" or "Review entire `src/main/kotlin/` against rules". Batches multiple files into one Claude session with the rule prompt cached once.

**Why**: Scales the per-file workflow to PR-level review without leaving the IDE.

### 8. Severity threshold filter
UI toggle in the tool window to hide INFO / WARN findings, leaving only ERROR. Persisted in settings.

**Why**: Reduce noise when a project has many INFO findings.

## v2.0 candidates (architectural change)

### 9. Pre-commit hook integration
Optional opt-in: when user commits, run `Review Git Diff` automatically and block the commit if ERROR-severity findings exist. Mirror the way ESLint pre-commit hooks work.

**Why**: This was discussed but cut from MVP. v2.0 has the right shape (Git API native, queued reviews, exit-code semantics).

### 10. Team license + shared settings
For teams, allow centralized rule-file location (git URL or shared drive) and a single license shared across N seats. Marketplace supports this via team licensing.

**Why**: Doubles ARPU for sales into teams.

### 11. Cross-IDE rule sync
Read `.cursorrules`, `.windsurfrules`, `.github/copilot-instructions.md` automatically alongside `CLAUDE.md` / `AGENTS.md`. Show which file each rule came from.

**Why**: Teams using multiple AI tools want one source of truth. Becoming the unifier across tools = stickier.

## Out of scope (won't build unless data demands)

- Multi-LLM provider abstraction (OpenAI/Gemini/etc.) — Claude is our pitch, dilution risk
- IDE plugins beyond JetBrains — that's a separate product (VS Code variant)
- Free tier — BYOK already enables low-cost trial, free tier complicates licensing
- Chat interface — not aligned with "single-purpose reviewer" positioning

## Decision gates

- **v1.1 ship trigger**: 25+ paid users, OR 3+ months since v1.0 launch
- **v1.2 ship trigger**: 100+ paid users, OR meaningful churn signal pointing to specific feature gap
- **v2.0 ship trigger**: 250+ paid users, OR team license inquiries from 3+ orgs
