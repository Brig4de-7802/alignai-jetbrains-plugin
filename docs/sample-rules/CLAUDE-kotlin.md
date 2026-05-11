# Project Rules — Kotlin

A starter `CLAUDE.md` for Kotlin projects. Drop into your repo root, edit to taste.

## Severity legend

- **error**: must be fixed before merge
- **warn**: should be fixed unless there's a documented exception
- **info**: stylistic preference, fix when convenient

---

## Nullability

- **no-platform-types**: Avoid leaving platform types (`T!`) in public APIs. Always declare explicit nullability for return types and parameters of public functions. _error_
- **no-not-null-assertion**: Never use the `!!` operator. Prefer `requireNotNull(x) { "msg" }` or `checkNotNull(x) { "msg" }` for assertion semantics. _error_
- **null-throw**: Don't `throw NullPointerException(...)`. Use `IllegalStateException` or `IllegalArgumentException` with a descriptive message. _error_

## Coroutines

- **no-globalscope**: `GlobalScope` is forbidden. Use a scope tied to your component's lifecycle (e.g. `viewModelScope`, `lifecycleScope`, an injected `CoroutineScope`). _error_
- **no-runblocking-prod**: `runBlocking { ... }` is only allowed in tests and CLI entry points. In library or app code, use proper suspending functions. _warn_
- **dispatchers-injected**: Dispatchers (`Dispatchers.IO` etc.) should be injected, not hardcoded, so tests can swap them. _info_

## Logging & I/O

- **no-println-production**: `println` is forbidden outside tests. Use the project's logger (`org.slf4j.Logger` or `java.util.logging.Logger`). _warn_
- **no-printstacktrace**: `e.printStackTrace()` is forbidden. Log via the logger with full context. _warn_

## Code hygiene

- **no-todo-comments**: `TODO:` / `FIXME:` comments must reference a tracked issue (e.g. `// TODO(#1234): ...`). _warn_
- **no-magic-numbers**: Numeric literals greater than 1 in business logic should be named constants. Exceptions: array indices, version numbers, HTTP status codes, math constants in a private function. _info_
- **immutable-default**: Prefer `val` over `var`. `var` is allowed for loop counters, mutable state inside a single function, and `lateinit` cases. _info_

## Tests

- **test-no-network**: Tests must not make real network calls. Use MockWebServer or fakes. _error_
- **test-no-sleep**: Tests must not call `Thread.sleep(...)`. Use `runTest`, `TestDispatcher`, or polling with explicit timeout. _warn_
- **test-isolation**: Each test must be independently runnable. No shared mutable state between tests. _warn_
