# 14 - Error Handling & Debugging

## Overview
Errors are inevitable. JavaScript distinguishes **synchronous** errors (thrown
during execution) from **asynchronous** rejections (from promises/async code).
Robust applications catch, classify, surface, and recover from errors instead of
crashing. This note covers the error object model, `try/catch/finally`, async
error handling, custom errors, and debugging strategies.

## Why it matters
- Unhandled errors crash UIs and servers, and hide the real cause.
- Good error boundaries and messages turn opaque failures into actionable ones.
- Interviewers probe `try/catch` scope, async rejection, and error types.

---

## The `Error` object
```js
const err = new Error('Something broke');
err.message;  // "Something broke"
err.name;     // "Error"
err.stack;    // stack trace (non-standard but universal)
err.cause;    // optional underlying error (ES2022)
```

### Built-in error types
| Type | Typical cause |
|------|---------------|
| `Error` | generic |
| `TypeError` | wrong type / calling non-function / null access |
| `ReferenceError` | using an undeclared variable |
| `RangeError` | value out of allowed range (e.g. `Array(-1)`) |
| `SyntaxError` | invalid code (parse time / `JSON.parse`) |
| `URIError` | malformed URI in `encode/decodeURI` |
| `EvalError` | legacy `eval` misuse (rare) |
| `AggregateError` | multiple errors (e.g. `Promise.any`) |

```js
try { null.foo; } catch (e) { e instanceof TypeError; } // true
try { JSON.parse('{'); } catch (e) { e instanceof SyntaxError; } // true
```

---

## `try / catch / finally`

```js
try {
  riskyOperation();
} catch (err) {
  console.error('Failed:', err.message);
} finally {
  cleanup(); // always runs, even if return/throw
}
```

```mermaid
flowchart TD
    Try["try block"] -->|no throw| Finally["finally"]
    Try -->|throw| Catch["catch (err)"]
    Catch --> Finally
    Finally --> After["continue after try"]
    Try -->|return| Finally
```

### Rules & scope
- `catch` receives the thrown value (any type — `throw 'string'` is legal but
  unwise; throw `Error` objects).
- `catch` block is **block-scoped** — `err` is not visible outside.
- `finally` runs even if `try` returns or `catch` rethrows.
- `try` only catches **synchronous** errors in its own execution — not errors
  thrown inside later async callbacks.

```js
try {
  setTimeout(() => { throw new Error('async'); }, 0);
} catch (e) {
  // NEVER runs — the throw happens after try/catch has exited
}
```

---

## Custom errors
```js
class ValidationError extends Error {
  constructor(message, field) {
    super(message);
    this.name = 'ValidationError';
    this.field = field;
  }
}

try {
  throw new ValidationError('Email is required', 'email');
} catch (e) {
  if (e instanceof ValidationError) console.log(e.field);
}
```

### Error cause chaining (ES2022)
```js
try {
  await loadConfig();
} catch (err) {
  throw new Error('App failed to start', { cause: err });
}
```

---

## Async error handling

### Promises
```js
fetch('/api')
  .then(res => res.json())
  .catch(err => console.error(err))
  .finally(() => hideSpinner());
```

### `async`/`await`
```js
async function load() {
  try {
    const res = await fetch('/api');
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    return await res.json();
  } catch (err) {
    console.error(err);
    throw err; // rethrow if the caller should handle it
  }
}
```

### Promise combinators & failures
```js
await Promise.all([a, b]);       // rejects on first failure
await Promise.allSettled([a, b]); // never rejects; inspect statuses
await Promise.race([a, b]);      // settles with first to settle
await Promise.any([a, b]);       // first fulfilled; AggregateError if all fail
```

```mermaid
flowchart LR
    All["Promise.all"] -->|first reject| Fail["rejects"]
    AllSettled["Promise.allSettled"] -->|always| Results["array of {status,value|reason}"]
    Race["Promise.race"] -->|first settle| First["value or reason"]
    Any["Promise.any"] -->|first fulfill| Ok["value / AggregateError"]
```

> Forgetting `await` inside `try/catch` means the rejection escapes:
> `try { doAsync(); } catch {}` will **not** catch unless awaited or returned.

---

## Global error hooks
```js
window.addEventListener('error', (e) => report(e.error));
window.addEventListener('unhandledrejection', (e) => report(e.reason));

// Node
process.on('uncaughtException', (e) => { log(e); process.exit(1); });
process.on('unhandledRejection', (e) => { log(e); });
```
Use these as **last resorts** for logging, not primary control flow.

---

## Error-handling strategy
```mermaid
flowchart TD
    Op["Operation"] --> Local{"Recoverable?"}
    Local -->|yes| Handle["Handle locally (retry, fallback, message)"]
    Local -->|no| Bubble["Bubble up with context"]
    Bubble --> Boundary["Boundary: UI error state / server 500"]
    Handle --> Log["Log with context"]
    Boundary --> Log
```

- **Handle where you can recover**; otherwise add context and rethrow.
- Never swallow errors silently (`catch {}`).
- Prefer failing fast for programmer errors; handle expected errors gracefully.
- Distinguish **operational** errors (network down) from **programmer** errors.

---

## Debugging techniques
- `console.log`, `console.table`, `console.trace` for control flow.
- `debugger;` to pause in DevTools; conditional breakpoints.
- `console.assert(cond, msg)` to flag violated assumptions.
- Network tab for HTTP failures; Performance tab for slow code.
- `performance.now()` / `console.time` for timing.
- Source maps to debug bundled/transpiled code.

## Common Pitfalls
- Empty `catch {}` swallowing errors.
- Catching async errors without `await`/return.
- Throwing strings/numbers instead of `Error` objects (lose stack).
- Over-broad `try` wrapping unrelated code.
- Using `finally` for `return` (its return overrides the try/catch return).
- Relying on `err.message` matching in conditionals (brittle).

## Revision Points
1. `try/catch` catches **synchronous** throws; `finally` always runs.
2. Async rejections need `await`/`.catch` or `unhandledrejection`.
3. Extend `Error` for custom, typed, catchable errors.
4. `Promise.allSettled` never rejects; `any` uses `AggregateError`.
5. Handle recoverable errors locally, add context and rethrow otherwise.

## Practice Exercises

1. **Basic — try/catch/finally.** Call a `riskyOperation()` that throws inside `try`, log the error in `catch`, and set a flag in `finally`. Expected: the error is logged and `finally` always runs.
2. **Intermediate — Custom error with cause.** Extend `Error` as `ValidationError` with a `field`, catch it, and rethrow a wrapper using `{ cause: err }`. Expected: `instanceof ValidationError` is `true`, the field prints, and `cause` is preserved.
3. **Challenge — Async boundaries.** Run `Promise.allSettled` over mixed requests, register an `unhandledrejection` handler, and rethrow at the UI boundary. Expected: a status summary, exactly one global log, and the caller receives the error.
