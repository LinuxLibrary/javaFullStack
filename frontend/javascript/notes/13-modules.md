# 13 - Modules (ESM & CommonJS)

## Overview
A **module** is a JavaScript file with its own scope that explicitly exports
values and imports what it needs from other modules. Modules replace the old
pattern of global scripts and IIFEs. Modern JavaScript uses **ES Modules
(ESM)** (`import`/`export`), while Node.js historically used **CommonJS (CJS)**
(`require`/`module.exports`).

## Why it matters
- Encapsulation: each file has private scope, no globals leaking.
- Explicit dependencies make code easier to reason about and tree-shake.
- ESM is the standard across browsers, bundlers (Vite, webpack), and Node.

---

## ES Modules (ESM)

### Exporting
```js
// math.js
export const PI = 3.14159;
export function add(a, b) { return a + b; }
export class Vector {}

// default export (one per module)
export default function subtract(a, b) { return a - b; }
```

### Importing
```js
import subtract, { PI, add, Vector } from './math.js';        // named + default
import * as math from './math.js';                            // namespace
import { add as sum } from './math.js';                       // rename
```

### In the browser
```html
<script type="module" src="./app.js"></script>
```
- Modules are **deferred** by default (execute after HTML parsing).
- Each module executes **once**, in strict mode, with its own scope.
- Must be served over HTTP(S) — `file://` blocks module loading (CORS).

### Dynamic import
```js
const { heavy } = await import('./heavy.js'); // code-splitting at runtime
```

```mermaid
flowchart LR
    App["app.js"] -->|import| A["math.js"]
    App -->|import| B["render.js"]
    B -->|import| C["dom.js"]
    A -.->|export add, PI| App
    C -.->|export mount| B
```

### Live bindings
ESM imports are **live read-only views** of the exported binding:
```js
// counter.js
export let count = 0;
export function increment() { count++; }

// app.js
import { count, increment } from './counter.js';
increment();
console.log(count); // 1 — reflects the live value
```
Assigning to an imported binding is a **SyntaxError**.

### Hoisting & circular imports
- `import`/`export` are hoisted; imports are evaluated before module body.
- Circular imports are allowed but the partially-initialized module may expose
  `undefined` — design to avoid cycles.

---

## CommonJS (CJS)
```js
// math.cjs / Node default
const { PI, add } = require('./math');          // import
module.exports = { PI, add };                    // named export
module.exports = subtract;                       // or a single export
exports.foo = 'bar';                             // shorthand
```
- `require` is **synchronous** and returns the `module.exports` object.
- Each module is wrapped in a function giving it `__dirname`, `__filename`,
  `module`, `exports`, `require`.
- Values are **copied** at require time (not live bindings).

---

## ESM vs CJS
| Aspect | ESM | CommonJS |
|--------|-----|----------|
| Syntax | `import`/`export` | `require`/`module.exports` |
| Loading | async/static, top-level | sync, runtime |
| Bindings | live, read-only | copies |
| Scope | module scope + strict | function wrapper |
| Top-level `await` | yes (ESM) | no |
| Tree-shaking | yes | limited |
| `this` at top level | `undefined` | `module.exports` |
| File/flag | `.mjs` or `"type":"module"` | `.cjs` or default |

```mermaid
flowchart TD
    Choice{"Node project type"} -->|"package.json type: module"| ESM["ESM (.js treated as ESM)"]
    Choice -->|"type: commonjs / default"| CJS["CJS"]
    ESM --> Both["Can dynamic-import CJS"]
    CJS --> Both
```

---

## Package configuration
```json
{
  "type": "module",
  "exports": {
    ".": { "import": "./dist/index.js", "require": "./dist/index.cjs" }
  }
}
```
- `"type": "module"` makes `.js` files ESM in Node.
- Use explicit `.mjs`/`.cjs` extensions when mixing.

---

## Best practices
- Prefer **named exports** for discoverability and easier refactoring/diffs.
- Keep one public API per module (`index.js` barrel) but avoid over-barreling.
- Avoid deep folder barriers; group by feature.
- Use dynamic `import()` for routes and heavy dependencies (lazy loading).
- Keep modules free of side effects at the top level so bundlers can tree-shake.

## Common Pitfalls
- Mixing `require` and `import` in the same ESM file (not allowed).
- Forgetting `type="module"` in the browser `<script>`.
- Circular imports producing `undefined` exports.
- Assuming ESM gives copies (they are live bindings).
- Serving modules over `file://` (blocked by CORS).
- Importing without extensions in the browser (paths must be exact/relative).

## Revision Points
1. Modules have private scope and explicit exports/imports.
2. ESM uses static `import`/`export`; CJS uses synchronous `require`.
3. ESM imports are **live, read-only** bindings.
4. Browser modules need `type="module"` and HTTP serving.
5. Use `import()` for runtime code-splitting.

## Practice Exercises

1. **Basic — Named and default exports.** Export `PI`/`add` as named exports and `subtract` as default, then import with a rename. Expected: `sum(2, 3)` returns `5` and `subtract(5, 3)` returns `2`.
2. **Intermediate — Live bindings.** Export `let count = 0` and `increment()`, import both, call `increment()`, and log `count`. Expected: `1`, because ESM imports are live read-only bindings.
3. **Challenge — Lazy + dual package.** Load a heavy module with `await import()` on a button click and configure `package.json` `exports` with `import`/`require` entries. Expected: the heavy chunk loads only on demand and both ESM and CJS consumers resolve.
