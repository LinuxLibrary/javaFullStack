# 15 - Browser Storage & Cookies

## Overview
Web apps persist data on the client using several mechanisms: **cookies**,
**localStorage**, **sessionStorage**, **IndexedDB**, and the **Cache API**. Each
differs in capacity, lifetime, scope, and whether it is sent to the server.
Choosing the right one matters for performance, correctness, and security.

## Why it matters
- Auth tokens, preferences, caching, and offline data all need the right store.
- Cookies are involved in **every HTTP request** — misuse hurts performance and
  security (XSS/CSRF).
- Storage is often the difference between a snappy app and a leaky one.

---

## Comparison at a glance
| Store | Capacity | Lifetime | Sent to server | Sync? | Access |
|-------|----------|----------|----------------|-------|--------|
| Cookies | ~4 KB each | configurable expiry | **yes** (every request) | sync | `document.cookie` |
| localStorage | ~5–10 MB | until cleared | no | sync | `window.localStorage` |
| sessionStorage | ~5 MB | until tab closes | no | sync | `window.sessionStorage` |
| IndexedDB | large (hundreds MB) | until cleared | no | async | `indexedDB` |
| Cache API | large | until cleared | no | async | `caches` |

```mermaid
flowchart TD
    Root["Client storage"] --> Sync["Synchronous<br/>localStorage / sessionStorage / cookies"]
    Root --> Async["Asynchronous<br/>IndexedDB / Cache API"]
    Sync --> Small["Small data, quick reads"]
    Async --> Large["Large / structured / offline data"]
```

---

## Cookies
Small key-value pairs stored per-domain and **automatically sent** with HTTP
requests to that domain.

```js
document.cookie = 'theme=dark; path=/; max-age=31536000; SameSite=Lax';
document.cookie = 'token=abc; Secure; HttpOnly'; // HttpOnly ignored by JS!
```
- `HttpOnly` — **cannot** be set/read by JS; must be set by the server. Critical
  for session cookies (protects against XSS token theft).
- `Secure` — only sent over HTTPS.
- `SameSite=Strict|Lax|None` — CSRF mitigation (`None` requires `Secure`).
- `Max-Age`/`Expires` — persistence; omit for a session cookie.

```mermaid
sequenceDiagram
    participant B as Browser
    participant S as Server
    B->>S: GET /page (with all matching cookies)
    S-->>B: Set-Cookie: session=...; HttpOnly; Secure; SameSite=Lax
    B->>S: GET /api (cookie sent automatically)
```

> **Security:** store session tokens in `HttpOnly; Secure; SameSite` cookies —
> not in `localStorage` — to reduce XSS token theft. See CSRF protections for
> state-changing requests.

---

## localStorage
Persistent, string-only, synchronous key-value store scoped to the **origin**.

```js
localStorage.setItem('theme', 'dark');
localStorage.getItem('theme');     // "dark" or null
localStorage.removeItem('theme');
localStorage.clear();
localStorage.length;
localStorage.key(0);               // key by index
```

### Storing objects — serialize manually
```js
localStorage.setItem('user', JSON.stringify({ id: 1, name: 'A' }));
const user = JSON.parse(localStorage.getItem('user') ?? 'null');
```
- Values are always **strings**; `setItem(1, 2)` stores `"2"`.
- **Synchronous** — large writes block the main thread; keep it small.
- Shared across all tabs of the same origin; a `storage` event fires in *other*
  tabs on change.

```js
window.addEventListener('storage', (e) => {
  if (e.key === 'theme') applyTheme(e.newValue);
});
```

---

## sessionStorage
Same API as `localStorage`, but scoped to a **single tab/session**:
- Survives reloads and restores.
- Cleared when the tab closes.
- Not shared with other tabs (even same origin).

Great for multi-step forms and per-tab drafts.

```js
sessionStorage.setItem('draft', textarea.value);
```

---

## IndexedDB
A full **transactional, asynchronous** object database for large structured
data (blobs, files, big lists). It is event/callback-based (or promise-wrapped
via libraries).

```js
const open = indexedDB.open('app', 1);

open.onupgradeneeded = (e) => {
  const db = e.target.result;
  const store = db.createObjectStore('notes', { keyPath: 'id', autoIncrement: true });
  store.createIndex('byTag', 'tag', { unique: false });
};

open.onsuccess = (e) => {
  const db = e.target.result;
  const tx = db.transaction('notes', 'readwrite');
  tx.objectStore('notes').add({ title: 'Hello', tag: 'misc' });
  tx.oncomplete = () => console.log('saved');
};
```

```mermaid
sequenceDiagram
    participant App
    participant DB as IndexedDB
    App->>DB: open(name, version)
    DB-->>App: onupgradeneeded (schema)
    DB-->>App: onsuccess (db)
    App->>DB: transaction(store, mode)
    App->>DB: add/put/get/delete
    DB-->>App: oncomplete
```

- Stores structured-clonable values (objects, arrays, blobs, dates).
- **Asynchronous** — never blocks the main thread.
- Best for offline-first apps, caching, and large datasets. Consider a wrapper
  like `idb` to use Promises instead of events.

---

## Cache API (Service Workers)
Stores **Request/Response** pairs, used by Service Workers to serve assets
offline.

```js
const cache = await caches.open('v1');
await cache.addAll(['/', '/app.js', '/style.css']);

self.addEventListener('fetch', (event) => {
  event.respondWith(
    caches.match(event.request).then((hit) => hit || fetch(event.request))
  );
});
```
This is the backbone of offline-first PWAs (cache-first / network-first
strategies).

---

## Choosing the right store
```mermaid
flowchart TD
    Start["Need to persist data?"] --> Server{"Needed by server<br/>on every request?"}
    Server -->|yes| Cookie["Cookie (HttpOnly if sensitive)"]
    Server -->|no| Size{"Huge / structured /<br/>binary data?"}
    Size -->|yes| IDB["IndexedDB"]
    Size -->|no| Life{"Per-tab only?"}
    Life -->|yes| Session["sessionStorage"]
    Life -->|no| Local["localStorage"]
```

| Need | Use |
|------|-----|
| Auth session (server) | `HttpOnly; Secure; SameSite` cookie |
| User preference (theme) | `localStorage` |
| Per-tab form draft | `sessionStorage` |
| Offline assets / PWA | Cache API + Service Worker |
| Large local dataset | IndexedDB |

---

## Security & privacy
- **XSS**: never render untrusted data into `innerHTML`; any script can read
  `localStorage`/`sessionStorage`. Keep tokens in `HttpOnly` cookies.
- **CSRF**: cookies are sent automatically — use `SameSite` + CSRF tokens for
  state-changing requests.
- **Quota**: browsers impose per-origin limits; handle `QuotaExceededError`.
- **Private mode**: some browsers restrict or throw on storage.
- **Do not store secrets** (passwords, API keys) in any client storage.

## Common Pitfalls
- Storing objects without `JSON.stringify` (get `"[object Object]"`).
- Assuming `localStorage` is shared with `sessionStorage` (different scopes).
- Blocking the main thread with large synchronous writes.
- Expecting `HttpOnly` cookies to be visible in JS (they aren't).
- Relying on storage in private browsing without a fallback.
- Using `localStorage` for tokens, exposing them to XSS.

## Revision Points
1. Cookies are small, auto-sent to the server, and support `HttpOnly`/`Secure`.
2. `localStorage` persists across sessions; `sessionStorage` is per-tab.
3. Both web storage APIs store **strings only** — serialize with JSON.
4. IndexedDB is async, large-capacity, and transactional.
5. Cache API + Service Worker enable offline PWAs.
6. Never store secrets client-side; protect tokens with `HttpOnly` cookies.

## Practice Exercises

1. **Basic — JSON round-trip.** Store a user object with `JSON.stringify`, then read it with `JSON.parse(localStorage.getItem('user') ?? 'null')`. Expected: the object round-trips and a missing key yields `null`.
2. **Intermediate — Draft + cross-tab theme.** Keep a form draft in `sessionStorage` and listen for the `storage` event to apply a theme kept in `localStorage`. Expected: the draft stays per-tab and the other tab updates its theme.
3. **Challenge — Pick the right store.** Set a session cookie (`HttpOnly; Secure; SameSite=Lax`) from the server, store notes in IndexedDB, and cache assets with the Cache API. Expected: JS cannot read the session cookie, notes persist, and cached assets load offline.
