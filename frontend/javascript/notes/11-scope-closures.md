# 11 - Scope, Hoisting & Closures

## Overview
**Scope** determines where a variable is visible. **Hoisting** describes how
declarations are processed before code runs. A **closure** is a function that
"remembers" the variables from the scope in which it was created, even after
that scope has finished executing. Closures are the foundation of modules,
callbacks, event handlers, memoization, and React hooks.

## Why it matters
- Every `this`/scope bug, stale-closure bug, and memory leak traces back here.
- Closures enable private state and functional patterns without classes.
- Interviewers test closures constantly because they reveal real understanding.

---

## Types of scope
```mermaid
flowchart TD
    Global["Global scope"] --> Function["Function scope (var/params)"]
    Function --> Block["Block scope (let/const)"]
    Block --> Lexical["Lexical (static) — determined by source position"]
```

| Scope | Created by | Holds |
|-------|-----------|-------|
| Global | script top level | `var`, undeclared, globals |
| Function | each call | `var`, `let`, `const`, params |
| Block | `{}`, `if`, `for`, `try` | `let`, `const` |
| Module | each ES module | top-level bindings (not global) |

JavaScript uses **lexical (static) scoping**: a function's scope is decided by
*where it is written*, not where it is called.

```js
const x = 'global';
function outer() {
  const x = 'outer';
  function inner() { return x; }   // resolves to 'outer' lexically
  return inner;
}
outer()();  // 'outer' — not affected by call site
```

---

## Hoisting
JavaScript moves **declarations** to the top of their scope before execution.

```js
hoisted();            // works — function declaration fully hoisted
function hoisted() {}

// varHoisted();      // TypeError: varHoisted is not a function
var varHoisted = function () {};

console.log(v);       // undefined (var hoisted, uninitialized)
var v = 1;

// console.log(l);    // ReferenceError (TDZ)
let l = 1;
```

| Declaration | Hoisted? | Initial value |
|-------------|----------|---------------|
| `function foo(){}` | yes (whole body) | callable |
| `var x` | yes | `undefined` |
| `let x` / `const x` | yes (TDZ) | uninitialized → error |
| `class C` | yes (TDZ) | uninitialized → error |

```mermaid
flowchart LR
    Compile["Compile phase:<br/>scan & register declarations"] --> Run["Execution phase:<br/>assign values top-to-bottom"]
```

---

## Closures
> A closure is the combination of a function and the lexical environment within
> which that function was declared.

```js
function makeCounter() {
  let count = 0;
  return function () {
    count += 1;      // closes over `count`
    return count;
  };
}

const counter = makeCounter();
counter(); // 1
counter(); // 2
counter(); // 3  — `count` persists between calls
```

`count` is not global and not in the caller's scope, yet survives because the
returned function holds a reference to its environment.

```mermaid
stateDiagram-v2
    [*] --> Created: makeCounter() -> count = 0
    Created --> Call1: counter() -> 1
    Call1 --> Call2: counter() -> 2
    Call2 --> Call3: counter() -> 3
```

### Practical uses

**Private state (module pattern):**
```js
const bank = (() => {
  let balance = 0;
  return {
    deposit: (n) => (balance += n),
    getBalance: () => balance,
  };
})();
```

**Memoization:**
```js
function memoize(fn) {
  const cache = new Map();
  return (arg) => {
    if (!cache.has(arg)) cache.set(arg, fn(arg));
    return cache.get(arg);
  };
}
```

**Event handlers capturing loop values:**
```js
for (let i = 0; i < 3; i++) {
  setTimeout(() => console.log(i), 0); // 0 1 2 — `let` gives per-iteration binding
}
// With `var`, all print 3 (shared binding)
```

**Function factories / partial application:**
```js
const multiply = (a) => (b) => a * b;
const double = multiply(2);
double(5); // 10
```

---

## The classic closure bug
```js
// BUG with var
for (var i = 0; i < 3; i++) {
  setTimeout(() => console.log(i)); // 3 3 3
}

// FIX 1: let (block-scoped per iteration)
for (let i = 0; i < 3; i++) {
  setTimeout(() => console.log(i)); // 0 1 2
}

// FIX 2: IIFE capturing current value
for (var j = 0; j < 3; j++) {
  (function (k) { setTimeout(() => console.log(k)); })(j);
}
```

---

## `this`, scope, and closures
- Arrow functions **don't** have their own `this`; they capture `this` from the
  enclosing lexical scope.
- Regular functions get `this` at call time (depends on how they're called).
- Closures capture **variables by reference**, so mutating the variable later is
  visible inside the closure — the source of "stale UI state" bugs when a
  callback captures an old render's variable.

---

## Memory considerations
- A closure keeps its captured environment alive as long as the closure exists.
- Long-lived closures (event listeners, timers) can retain large objects →
  leaks. Remove listeners and clear timers when done.
- Debug leaks with DevTools Memory heap snapshots.

## Common Pitfalls
- Using `var` in loops with async callbacks (shared binding).
- Expecting a function declaration inside a block to be block-scoped
  (behavior differs across engines; prefer `let` + function expression).
- Capturing a mutable variable and reading it later (unexpected value).
- Forgetting to clean up listeners/timers → retained closures → leaks.
- Confusing `this` binding with lexical scope.

## Revision Points
1. Scoping is lexical — decided by where code is written.
2. `var` hoists to `undefined`; `let`/`const` hoist into the TDZ.
3. A closure = function + its captured lexical environment.
4. `let` in loops creates a fresh binding per iteration; `var` does not.
5. Closures retain memory; clean up listeners and timers.

## Practice Exercises

1. **Basic — Counter.** Write `makeCounter()` that closes over `count` and returns an incrementing function. Expected: successive calls print `1`, `2`, `3`.
2. **Intermediate — Fix the loop.** Print `0 1 2` using `let`, then reproduce the `var` bug and fix it with an IIFE. Expected: both fixed versions print `0 1 2`.
3. **Challenge — Memoize and clean up.** Memoize a slow `square` function, keep a bank `balance` private, and store/`clearTimeout` a timer. Expected: repeated calls hit the cache, `balance` is inaccessible, and the timer is cleared.
