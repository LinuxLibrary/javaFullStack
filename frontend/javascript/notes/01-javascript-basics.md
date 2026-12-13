# 01 - JavaScript Basics

## Overview
JavaScript is the programming language of the web. It runs in browsers (via the
JS engine, e.g. V8 in Chrome, SpiderMonkey in Firefox, JavaScriptCore in
Safari) and on servers via Node.js. It is **single-threaded**, **dynamically
typed**, **prototype-based**, and **multi-paradigm** (supports imperative,
object-oriented, and functional styles).

## Why it matters
- It is the only language browsers execute natively — it powers every
  interactive UI on the web.
- The same language runs full-stack (browser + Node.js).
- Its quirks (`var`, coercion, `this`) are frequent interview topics; knowing
  them prevents subtle bugs.

---

## How JavaScript runs
```mermaid
flowchart LR
    Source["Source .js"] --> Parser["Parser → AST"]
    Parser --> Compile["(JIT) Compiler"]
    Compile --> Exec["Execution Context"]
    Exec --> Memory["Memory Heap"]
    Exec --> Stack["Call Stack"]
    Stack --> Loop["Event Loop"]
    Loop --> Queues["Callback / Microtask queues"]
    Queues --> Stack
```

- **Call stack** — tracks function calls (LIFO). Stack overflow = too deep.
- **Heap** — where objects live (unstructured memory).
- **Event loop** — moves queued callbacks onto the stack when it is empty.
- **Microtasks** (promises) run before **macrotasks** (`setTimeout`).

---

## Declarations: `var`, `let`, `const`

| Feature | `var` | `let` | `const` |
|---------|-------|-------|---------|
| Scope | function/global | block `{}` | block `{}` |
| Hoisting | hoisted, initialized `undefined` | hoisted, **TDZ** | hoisted, **TDZ** |
| Reassign | yes | yes | **no** |
| Redeclare | yes | no | no |
| Must init | no | no | **yes** |

```js
console.log(a); // undefined  (var hoisted)
var a = 10;

// console.log(b); // ReferenceError: TDZ for let
let b = 20;

const user = { name: 'Alice' };
user.name = 'Bob'; // OK — reference is const, contents are mutable
// user = {};      // TypeError — cannot reassign
```

### Temporal Dead Zone (TDZ)
`let`/`const` exist in the scope from the top but cannot be accessed until the
declaration line:

```mermaid
flowchart LR
    Start["block start"] --> TDZ["TDZ:<br/>reference throws"] --> Decl["let x = 1"] --> Usable["usable"]
```

> Prefer `const` by default; use `let` only when reassignment is needed. Avoid
> `var` in modern code.

---

## Data types

### Primitives (immutable, copied by value)
`number`, `bigint`, `string`, `boolean`, `undefined`, `null`, `symbol`.

- `number` — IEEE-754 double; includes `NaN`, `Infinity`, `-0`. **Not** safe
  for integers beyond 2^53−1 (use `bigint`).
- `symbol` — unique, non-string property keys.

### Reference types (objects, copied by reference)
`Object`, `Array`, `Function`, `Date`, `RegExp`, `Map`, `Set`, etc.

```js
let x = 1;         // value copy
let y = x; y++;    // x still 1

let o1 = { n: 1 };
let o2 = o1;       // same reference
o2.n = 99;         // o1.n === 99
```

```mermaid
flowchart TD
    subgraph Primitives
        A["x = 1"] --> B["y = 1 (copy)"]
    end
    subgraph References
        C["o1"] --> H["{n:1}"]
        D["o2"] --> H
    end
```

### `typeof` and quirks
```js
typeof 10;         // "number"
typeof "hi";       // "string"
typeof true;       // "boolean"
typeof undefined;  // "undefined"
typeof null;       // "object"  (historical bug)
typeof [];         // "object"  (use Array.isArray)
typeof function(){};// "function"
typeof Symbol();   // "symbol"
typeof 10n;        // "bigint"
```

### Truthy vs falsy
Falsy: `false`, `0`, `-0`, `0n`, `""`, `null`, `undefined`, `NaN`. Everything
else is truthy — including `[]`, `{}`, `"0"`, and `"false"`.

---

## Equality & coercion
```js
0 == false;          // true  (coercion)
0 === false;         // false (strict)
null == undefined;   // true
null === undefined;  // false
NaN === NaN;         // false (use Object.is / Number.isNaN)
Object.is(-0, 0);    // false
[,].includes(NaN);   // true (SameValueZero)
```
> Use `===` (and `!==`) everywhere. Use `Object.is` for `NaN`/`-0` edge cases.

### Implicit coercion traps
```js
"5" + 1;   // "51"  (string concat)
"5" - 1;   // 4     (numeric)
[] + {};   // "[object Object]"
1 + true;  // 2
```
Avoid relying on coercion; convert explicitly with `Number()`, `String()`,
`Boolean()`.

---

## Operators essentials
```js
// Nullish coalescing: default only for null/undefined
const port = config.port ?? 3000;

// Optional chaining: safe deep access
const city = user?.address?.city;

// Logical assignment
a ??= 10;  a ||= 5;  a &&= 99;

// Exponentiation, ternary, spread, rest
2 ** 10;  const t = ok ? 'y' : 'n';
const arr = [...xs];  function f(...args) {}
```

---

## Strict mode
`'use strict'` (or ESM's implicit strict) enables safer semantics:
- Assigning to undeclared variables throws.
- `this` is `undefined` in plain calls (not global).
- Duplicate parameters and octal literals are errors.

---

## Debugging
- `console.log`, `console.table`, `console.time/timeEnd`, `console.dir`.
- `debugger;` statement to break in DevTools.
- Node: `node --inspect-brk app.js`.

## Common Pitfalls
- Using `var` and leaking scope (e.g. inside loops).
- Relying on `==` and implicit coercion.
- Assuming `const` makes objects immutable (use `Object.freeze` if needed).
- `NaN !== NaN` in equality checks.
- Confusing `null` and `undefined` defaults (`??` vs `||`).
- Blocking the single thread with heavy synchronous work.

## Revision Points
1. `let`/`const` are block-scoped; `var` is function-scoped.
2. Primitives copy by value; objects copy by reference.
3. `===` for equality; `??` only falls back on null/undefined.
4. The event loop runs microtasks before macrotasks.
5. Prefer `const`, avoid `var`, convert types explicitly.

## Example files
- [code/C01/01sample.js](../code/C01/01sample.js) (basic variables and `console.log` output)

## Practice Exercises

1. **Basic — Safe default with nullish coalescing.** Given `const config = { retries: 0, timeout: null };`, log `config.retries ?? 3` and `config.timeout ?? 5000`. Expected output: `0` and `5000`.
2. **Intermediate — Block scope check.** Run a loop with `let i` from 1 to 3 that pushes `() => i` into an array, then log `funcs[0]()` and `funcs[2]()`. Expected output: `1` and `3`.
3. **Challenge — Type-safe comparison.** Write `isStrictEqual(a, b)` that returns `true` only for strict equality, but also treats `NaN` as equal to `NaN` using `Object.is`. Test with `(NaN, NaN)` and `(0, -0)`. Expected output: `true` and `false`.
