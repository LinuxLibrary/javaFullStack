# 13 - Modules (ESM & CommonJS) — Practice

Source: [13 - Modules (ESM & CommonJS)](../../javascript/notes/13-modules.md)

## Practice Exercises

1. **Basic — Named and default exports.** Export `PI`/`add` as named exports and `subtract` as default, then import with a rename. Expected: `sum(2, 3)` returns `5` and `subtract(5, 3)` returns `2`.
2. **Intermediate — Live bindings.** Export `let count = 0` and `increment()`, import both, call `increment()`, and log `count`. Expected: `1`, because ESM imports are live read-only bindings.
3. **Challenge — Lazy + dual package.** Load a heavy module with `await import()` on a button click and configure `package.json` `exports` with `import`/`require` entries. Expected: the heavy chunk loads only on demand and both ESM and CJS consumers resolve.
