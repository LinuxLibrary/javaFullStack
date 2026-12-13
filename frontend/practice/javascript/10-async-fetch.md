# 10 - Asynchronous JavaScript (Promises, async/await, fetch) — Practice

Source: [10 - Asynchronous JavaScript (Promises, async/await, fetch)](../../javascript/notes/10-async-fetch.md)

## Practice Exercises

1. **Basic — Safe GET.** `fetch` an endpoint, throw `new Error(\`HTTP ${res.status}\`)` when `!res.ok`, then `await res.json()`. Expected: parsed data, or `HTTP 404` for a missing path.
2. **Intermediate — Parallel vs sequential.** Time two 500ms promises using `Promise.all` versus awaiting them one after another. Expected: ~500ms parallel vs ~1000ms sequential.
3. **Challenge — Timeout and retry.** Abort a slow request after 5s with `AbortController`, retry twice with backoff, and summarize results with `Promise.allSettled`. Expected: aborted request, two retries, and a status summary with no unhandled rejection.
