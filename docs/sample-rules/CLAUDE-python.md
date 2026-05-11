# Project Rules — Python

A starter `CLAUDE.md` for Python projects. Drop into your repo root, edit to taste.

## Severity legend

- **error**: must be fixed before merge
- **warn**: should be fixed unless there's a documented exception
- **info**: stylistic preference, fix when convenient

---

## Exceptions

- **no-bare-except**: `except:` without a specific exception type is forbidden. Always catch a specific exception (`except ValueError:`) or use `except Exception:` if you really mean it. _error_
- **no-pass-except**: `except X: pass` swallows errors silently. Always log or re-raise. If you genuinely want to suppress, write `# noqa: silently-suppressed: <reason>`. _error_
- **no-broad-reraise**: Don't catch and re-raise the same exception just to log. The traceback already has the info. _info_

## Type hints

- **typed-public-api**: Public functions and methods must have type hints on all parameters and return types. _warn_
- **no-any-leak**: Returning `Any` from a public API is forbidden. Use `TypeVar`, `Union`, `Protocol`, or be specific. _warn_
- **typed-dataclass**: When a function takes 3+ related parameters, prefer a `@dataclass` or `TypedDict` over a positional argument list. _info_

## I/O & side effects

- **no-print-production**: `print(...)` is forbidden outside CLI entry points and tests. Use `logging`. _warn_
- **explicit-encoding**: `open(path)` must specify `encoding=` (typically `'utf-8'`). Implicit platform encoding is a portability bug. _error_
- **close-resources**: Use `with` statements for files, sockets, locks, and DB connections. Never rely on garbage collection to close. _error_

## Imports

- **no-wildcard-import**: `from x import *` is forbidden. Be explicit. _error_
- **no-relative-deep**: Don't use `..something` relative imports more than one level deep. Refactor or use absolute imports. _warn_
- **stdlib-first**: Order imports as stdlib → third party → local, with blank lines between groups. _info_

## Async

- **no-asyncio-run-nested**: Don't call `asyncio.run(...)` inside an already-running event loop. Use `await` instead. _error_
- **awaited-coroutines**: Calling a coroutine without `await` is forbidden — it returns a coroutine object that does nothing. _error_

## Tests

- **test-no-network**: Tests must not hit real network endpoints. Use `responses`, `httpx.MockTransport`, or fakes. _error_
- **test-no-time-sleep**: `time.sleep(...)` in tests is forbidden. Use freezegun, `monkeypatch.setattr(time, "sleep", lambda *_: None)`, or poll. _warn_
- **fixture-isolation**: Fixtures must not leak state between tests. Use `tmp_path`, `monkeypatch`, or reset patterns. _warn_

## Code hygiene

- **no-todo-comments**: `TODO:` / `FIXME:` must reference a tracked issue (e.g. `# TODO(#1234): ...`). _warn_
- **no-magic-numbers**: Numeric literals > 1 in business logic should be named constants. Exceptions: ranges, indices, math, HTTP status. _info_
