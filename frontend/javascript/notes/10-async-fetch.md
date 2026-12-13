# 10 - Asynchronous JavaScript (Promises, async/await, fetch)

## Overview
JavaScript is single-threaded but non-blocking: asynchronous work (network,
timers, I/O) is scheduled on the event loop. Modern async code uses
**Promises** and **async/await**, with `fetch` for HTTP.

## Diagram — Event loop
```mermaid
flowchart TD
    Call["Call stack"] -->|empty| Loop["Event loop"]
    Loop -->|check| Micro["Microtask queue (Promises)"]
    Loop -->|check| Macro["Macrotask queue (setTimeout, I/O)"]
    Micro -->|run all first| Loop
    Macro -->|then one at a time| Loop
```

## Callbacks (legacy)
```js
setTimeout(() => console.log('later'), 1000);
```
Nested callbacks ("callback hell") become hard to read.

## Promises
A Promise represents a future value: `pending` → `fulfilled` or `rejected`.
```js
const promise = new Promise((resolve, reject) => {
    const ok = true;
    setTimeout(() => ok ? resolve('data') : reject(new Error('fail')), 500);
});

promise
    .then(value => console.log(value))
    .catch(err => console.error(err))
    .finally(() => console.log('done'));
```

### Promise states
```mermaid
stateDiagram-v2
    [*] --> Pending
    Pending --> Fulfilled: resolve(value)
    Pending --> Rejected: reject(error)
    Fulfilled --> [*]
    Rejected --> [*]
```

## Promise combinators
```js
Promise.all([a, b, c]);        // all resolve, else rejects fast
Promise.allSettled([a, b]);    // waits for all, reports each
Promise.race([a, b]);          // first to settle
Promise.any([a, b]);           // first fulfilled
```

| Combinator | Resolves when | Rejects when |
|------------|---------------|--------------|
| `all` | all resolve | any rejects |
| `allSettled` | all settle | never |
| `race` | first settles | first rejects |
| `any` | first fulfills | all reject |

## async / await
Syntactic sugar over promises; makes async code read synchronously.
```js
async function loadProducts() {
    try {
        const res = await fetch('/api/products');
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        const products = await res.json();
        return products;
    } catch (err) {
        console.error('Failed:', err);
    }
}
```
- `async` functions always return a Promise.
- `await` pauses only the async function, not the thread.

## fetch API
```js
// GET
const res = await fetch('/api/products');

// POST JSON
const res = await fetch('/api/products', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ name: 'Pen', price: 2 })
});

// With auth
fetch('/api/orders', {
    headers: { Authorization: `Bearer ${token}` }
});
```
**Important**: `fetch` only rejects on network errors, **not** on HTTP 4xx/5xx.
Check `res.ok` manually.

## Parsing responses
```js
const json = await res.json();
const text = await res.text();
const blob = await res.blob();
```

## Request flow
```mermaid
sequenceDiagram
    participant UI
    participant Fetch
    participant Server
    UI->>Fetch: fetch(url)
    Fetch->>Server: HTTP request
    Server-->>Fetch: response
    Fetch-->>UI: Promise<Response>
    UI->>UI: await res.json()
```

## Concurrency
```js
// parallel (fast)
const [a, b] = await Promise.all([getA(), getB()]);

// sequential (slower, dependency)
const a = await getA();
const b = await getB();
```

## Timeouts & cancellation
```js
const controller = new AbortController();
const id = setTimeout(() => controller.abort(), 5000);

try {
    const res = await fetch('/slow', { signal: controller.signal });
} finally {
    clearTimeout(id);
}
```

## Error handling patterns
```js
async function safeFetch(url) {
    try {
        const res = await fetch(url);
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        return await res.json();
    } catch (err) {
        if (err.name === 'AbortError') return null;
        throw err;
    }
}
```

## Common Pitfalls
- Forgetting `await` (getting a Promise instead of data).
- Not checking `res.ok` (fetch resolves on 404/500).
- Running independent calls sequentially instead of `Promise.all`.
- Mixing callbacks and promises awkwardly.
- No timeout/cancellation → hanging requests.
- Unhandled promise rejections.

## Revision Points
1. Event loop: microtasks (Promises) run before macrotasks.
2. Promise states: pending → fulfilled/rejected.
3. `async/await` simplifies promise chains.
4. `fetch` resolves even on HTTP errors — check `res.ok`.
5. Use `Promise.all` for parallel work.

## Practice Exercises

1. **Basic — Safe GET.** `fetch` an endpoint, throw `new Error(\`HTTP ${res.status}\`)` when `!res.ok`, then `await res.json()`. Expected: parsed data, or `HTTP 404` for a missing path.
2. **Intermediate — Parallel vs sequential.** Time two 500ms promises using `Promise.all` versus awaiting them one after another. Expected: ~500ms parallel vs ~1000ms sequential.
3. **Challenge — Timeout and retry.** Abort a slow request after 5s with `AbortController`, retry twice with backoff, and summarize results with `Promise.allSettled`. Expected: aborted request, two retries, and a status summary with no unhandled rejection.
