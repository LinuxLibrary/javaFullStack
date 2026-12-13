# 15 - Browser Storage & Cookies — Practice

Source: [15 - Browser Storage & Cookies](../../javascript/notes/15-storage-cookies.md)

## Practice Exercises

1. **Basic — JSON round-trip.** Store a user object with `JSON.stringify`, then read it with `JSON.parse(localStorage.getItem('user') ?? 'null')`. Expected: the object round-trips and a missing key yields `null`.
2. **Intermediate — Draft + cross-tab theme.** Keep a form draft in `sessionStorage` and listen for the `storage` event to apply a theme kept in `localStorage`. Expected: the draft stays per-tab and the other tab updates its theme.
3. **Challenge — Pick the right store.** Set a session cookie (`HttpOnly; Secure; SameSite=Lax`) from the server, store notes in IndexedDB, and cache assets with the Cache API. Expected: JS cannot read the session cookie, notes persist, and cached assets load offline.
