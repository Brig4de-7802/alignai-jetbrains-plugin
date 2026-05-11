# Project Rules — TypeScript

A starter `CLAUDE.md` for TypeScript / Node projects. Drop into your repo root, edit to taste.

## Severity legend

- **error**: must be fixed before merge
- **warn**: should be fixed unless there's a documented exception
- **info**: stylistic preference, fix when convenient

---

## Types

- **no-any**: `any` is forbidden in production code. Use `unknown` + narrowing, or specific types. Exceptions allowed only in `*.d.ts` shims with a comment explaining why. _error_
- **no-non-null-assertion**: The `!` non-null assertion operator is forbidden. Use type guards, `??`, or explicit null checks. _error_
- **typed-public-api**: Exported functions and types must be fully typed. No inferred `any`. _warn_
- **prefer-readonly**: Class fields, constructor params, and exported data should be `readonly` unless mutation is required. _info_

## Errors

- **error-instance**: When throwing, throw `new Error(...)` (or a subclass), not strings or objects. _error_
- **typed-catch**: In `catch (e)`, narrow with `e instanceof Error` before accessing `.message` / `.stack`. _warn_
- **no-empty-catch**: `catch { }` with no handling is forbidden. Always log or re-throw. _error_

## Async

- **no-floating-promise**: Every Promise must be awaited or explicitly `.catch()`-handled. `void asyncFn()` is allowed for fire-and-forget with a comment. _error_
- **no-async-without-await**: An `async` function without any `await` is suspicious — convert to sync or add the actual async work. _info_
- **awaited-in-loop**: `for (const x of items) await f(x)` is sequential. Use `Promise.all(items.map(f))` for parallel I/O when order doesn't matter. _info_

## I/O & logging

- **no-console-production**: `console.log` / `console.error` are forbidden outside CLI entry points and tests. Use the project's logger (e.g. `pino`, `winston`). _warn_
- **no-process-exit**: `process.exit(...)` in library code is forbidden. Throw an error or return a Result type; let the caller decide. _error_

## Imports

- **no-default-export**: Prefer named exports for refactor safety and IDE discoverability. _info_
- **no-deep-relative**: Avoid `../../..` relative paths. Configure path aliases (`tsconfig.json paths`) or restructure. _warn_

## React (if applicable)

- **no-index-key**: Don't use array index as React `key` for items that can be reordered, added, or removed. _warn_
- **stable-deps**: `useEffect` / `useMemo` / `useCallback` dependency arrays must be exhaustive. _warn_
- **no-derived-state**: Don't store derived data in `useState`. Compute during render or `useMemo`. _info_

## Tests

- **test-no-network**: Tests must not make real HTTP calls. Use `msw`, `nock`, or a stubbed `fetch`. _error_
- **test-deterministic**: No `Math.random()` or `Date.now()` in test assertions without seeding/mocking. _warn_

## Code hygiene

- **no-todo-comments**: `TODO:` / `FIXME:` must reference a tracked issue (e.g. `// TODO(#1234): ...`). _warn_
- **no-magic-numbers**: Numeric literals > 1 in business logic should be named constants. _info_
