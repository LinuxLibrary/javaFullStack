# 14 - Error Handling & Debugging — Practice

Source: [14 - Error Handling & Debugging](../../javascript/notes/14-error-handling.md)

## Practice Exercises

1. **Basic — try/catch/finally.** Call a `riskyOperation()` that throws inside `try`, log the error in `catch`, and set a flag in `finally`. Expected: the error is logged and `finally` always runs.
2. **Intermediate — Custom error with cause.** Extend `Error` as `ValidationError` with a `field`, catch it, and rethrow a wrapper using `{ cause: err }`. Expected: `instanceof ValidationError` is `true`, the field prints, and `cause` is preserved.
3. **Challenge — Async boundaries.** Run `Promise.allSettled` over mixed requests, register an `unhandledrejection` handler, and rethrow at the UI boundary. Expected: a status summary, exactly one global log, and the caller receives the error.
