# 06 - HTML5 APIs & Modern HTML Features

## Overview
HTML5 is more than new tags — it exposes browser **APIs** to markup and
JavaScript: data attributes, client-side storage, drag-and-drop, history,
geolocation, and more. These features let static HTML become rich applications.

## `data-*` custom attributes
Attach custom data to elements without inventing non-standard attributes.
```html
<div id="product" data-id="42" data-price="19.99" data-tags="new,sale">
    Pen
</div>
```
Access via `dataset` (camelCase):
```js
const el = document.getElementById('product');
el.dataset.id;      // "42"
el.dataset.price;   // "19.99"
el.dataset.tags;    // "new,sale"
el.dataset.userId = '7';   // sets data-user-id
```
- Values are always strings.
- Great for wiring `data-*` → JS behavior (e.g., Bootstrap).
- Do not store secrets.

## Web Storage (localStorage & sessionStorage)
```js
localStorage.setItem('theme', 'dark');
const theme = localStorage.getItem('theme');
localStorage.removeItem('theme');
localStorage.clear();

sessionStorage.setItem('draft', '...');   // cleared when tab closes
```
| Aspect | localStorage | sessionStorage | Cookies |
|--------|--------------|----------------|---------|
| Lifetime | Until deleted | Tab session | Expiry |
| Scope | Origin | Tab | Origin + path |
| Size | ~5–10MB | ~5MB | ~4KB |
| Sent to server | No | No | Yes (headers) |
| API | Sync | Sync | `document.cookie` |

Store only non-sensitive data (JSON-stringify objects):
```js
localStorage.setItem('cart', JSON.stringify(items));
const items = JSON.parse(localStorage.getItem('cart') ?? '[]');
```

## History API (SPA navigation)
```js
history.pushState({ page: 2 }, '', '/products?page=2');
history.replaceState({}, '', '/home');

window.addEventListener('popstate', (e) => {
    console.log('location changed', location.pathname, e.state);
});
```
- Enables client-side routing without reloads.
- `pushState` adds an entry; `replaceState` replaces the current one.
- Server must serve the SPA shell for deep links.

## Drag and Drop API
```html
<div id="card" draggable="true">Drag me</div>
<div id="dropzone">Drop here</div>
```
```js
card.addEventListener('dragstart', e => {
    e.dataTransfer.setData('text/plain', card.id);
});

dropzone.addEventListener('dragover', e => e.preventDefault());

dropzone.addEventListener('drop', e => {
    e.preventDefault();
    const id = e.dataTransfer.getData('text/plain');
    dropzone.appendChild(document.getElementById(id));
});
```
Sequence: `dragstart` → `dragenter` → `dragover` → `drop` → `dragend`.
You must call `preventDefault()` on `dragover` to allow dropping.

```mermaid
sequenceDiagram
    participant Src as Draggable
    participant Tgt as Drop target
    Src->>Src: dragstart (set data)
    Src->>Tgt: dragenter
    Src->>Tgt: dragover (preventDefault)
    Src->>Tgt: drop (read data)
    Src->>Src: dragend
```

## Geolocation API
```js
navigator.geolocation.getCurrentPosition(
    pos => console.log(pos.coords.latitude, pos.coords.longitude),
    err => console.error(err.code, err.message),
    { enableHighAccuracy: true, timeout: 10000 }
);
```
- Requires user permission and **HTTPS**.
- Provide a fallback and explain why location is needed.

## Notification API
```js
if (Notification.permission === 'default') {
    await Notification.requestPermission();
}
new Notification('Order shipped', { body: 'Your order is on the way.' });
```

## Clipboard API
```js
await navigator.clipboard.writeText('Copied text');
const text = await navigator.clipboard.readText();
```

## Fetch (networking — see JS notes)
```js
const res = await fetch('/api/products');
const products = await res.json();
```
`fetch` is a modern replacement for `XMLHttpRequest`.

## `<template>` and `<slot>` (Web Components)
```html
<template id="card-template">
    <div class="card">
        <slot name="title">Default title</slot>
    </div>
</template>

<my-card>
    <span slot="title">Hello</span>
</my-card>
```
- `<template>` holds inert markup cloned by JS.
- `<slot>` is a placeholder for content projected into a custom element.

```js
const tpl = document.getElementById('card-template');
const clone = tpl.content.cloneNode(true);
document.body.appendChild(clone);

class MyCard extends HTMLElement {
    connectedCallback() {
        const tpl = document.getElementById('card-template');
        this.attachShadow({ mode: 'open' })
            .appendChild(tpl.content.cloneNode(true));
    }
}
customElements.define('my-card', MyCard);
```

## `<dialog>` — native modal
```html
<dialog id="confirm">
    <form method="dialog">
        <p>Delete this item?</p>
        <button value="cancel">Cancel</button>
        <button value="ok">Delete</button>
    </form>
</dialog>
```
```js
document.getElementById('confirm').showModal();
```
- Native modal with focus trapping and `::backdrop`.
- `method="dialog"` closes and returns the button `value`.

## `<details>` / `<summary>` — disclosure
```html
<details>
    <summary>What is Java?</summary>
    <p>A widely-used object-oriented programming language.</p>
</details>
```
Native, accessible accordion. Use the `open` attribute to start expanded.

## `<progress>` and `<meter>`
```html
<label for="p">Upload</label>
<progress id="p" value="70" max="100">70%</progress>

<meter value="0.8" min="0" max="1" low="0.3" high="0.7">80%</meter>
```

## Other modern attributes/elements
| Feature | Use |
|---------|-----|
| `loading="lazy"` | Lazy-load images/iframes |
| `contenteditable` | Inline editing |
| `spellcheck` | Spell checking |
| `enterkeyhint` | Mobile keyboard action |
| `inputmode` | Virtual keyboard type |
| `hidden` | Hide element |
| `<time datetime>` | Machine-readable dates |
| `<mark>` | Highlighted text |

## Feature detection
Don't assume APIs exist; detect and degrade gracefully.
```js
if ('geolocation' in navigator) {
    /* use it */
} else {
    /* fallback */
}
```
For CSS: `@supports (display: grid) { … }`.

## Progressive enhancement
```mermaid
flowchart LR
    Core["Core HTML content"] --> Enhanced["CSS styling"]
    Enhanced --> JS["JS enhances behavior"]
    JS -->|fails| Core
```
Build a working baseline, then layer enhancements. Never require JS for basic
content access.

## Common Pitfalls
- Storing tokens/secrets in `localStorage` (XSS can read it).
- Blocking the main thread with heavy work (use Web Workers).
- Not handling permission denials for geolocation/notifications.
- Forgetting `preventDefault()` on `dragover`.
- Deep-linked SPAs without server fallback.
- Using non-standard attributes instead of `data-*`.

## Revision Points
1. `data-*` + `dataset` connects markup to JS.
2. `localStorage` (persistent) vs `sessionStorage` (tab-scoped).
3. History API powers SPA routing.
4. Drag-and-drop requires `preventDefault` on `dragover`.
5. `<template>`/`<slot>`, `<dialog>`, `<details>` are modern native UI.
6. Detect features and enhance progressively.

## Practice Exercises

1. **Basic — Data attributes and storage.** Create a product card with `data-id` and `data-price`; on click, read them via `dataset` and save the chosen theme to `localStorage`. Expected: clicking shows the correct values and the theme persists after page reload.
2. **Intermediate — Native interactive elements.** Build a FAQ using `<details>/<summary>` and a delete confirmation using `<dialog>` opened with `showModal()` and a `method="dialog"` form. Expected: FAQ expands/collapses natively and the dialog traps focus and closes with the chosen button value.
3. **Challenge — Mini SPA-like interaction.** Combine a `<template>` to render cards, `history.pushState` to update `?view=` when switching views, and a `popstate` handler to restore state. Expected: cards render from the template, URL updates without reload, and back/forward restores the correct view.
