# 09 - DOM Manipulation & Events

## Overview
The **Document Object Model (DOM)** is the browser's tree representation of the
page. JavaScript can read and modify it, and react to user events. Understanding
the DOM and the event model is fundamental for frontend development.

## Diagram — DOM & event flow
```mermaid
flowchart TD
    Document --> html --> body --> div["#app"]
    div --> button["button#save"]
    Event["click event"] -->|capture: window→target| button
    button -->|bubble: target→window| Event
```

## Selecting elements
```js
const byId    = document.getElementById('save');
const one     = document.querySelector('.card');
const all     = document.querySelectorAll('.card'); // NodeList
```

## Reading & changing content
```js
el.textContent = 'Hello';          // safe, text only
el.innerHTML = '<b>Hello</b>';     // parses HTML → XSS risk!
el.setAttribute('href', '/home');
el.classList.add('active');
el.classList.toggle('hidden');
el.style.backgroundColor = '#eee';
```

## Creating & inserting
```js
const li = document.createElement('li');
li.textContent = 'New item';

const ul = document.querySelector('#list');
ul.appendChild(li);
ul.prepend(li);                // first child
li.remove();                   // remove
```

## Diagram — Element lifecycle
```mermaid
flowchart LR
    Create["createElement"] --> Configure["set text/attrs/classes"]
    Configure --> Insert["append/prepend/insertBefore"]
    Insert --> Update["update/remove"]
```

## Events
```js
const button = document.querySelector('#save');

button.addEventListener('click', (event) => {
    event.preventDefault();      // stop default (e.g., form submit)
    console.log('clicked', event.target);
});
```

### Common events
| Event | Fires when |
|-------|-----------|
| `click` | Element clicked |
| `submit` | Form submitted |
| `input` / `change` | Value changes |
| `keydown` / `keyup` | Keyboard |
| `mouseover` / `mouseout` | Hover |
| `DOMContentLoaded` | DOM ready |
| `load` | Full page + assets |

## Event object
```js
button.addEventListener('click', (e) => {
    e.target;            // element clicked
    e.currentTarget;     // element with listener
    e.preventDefault();
    e.stopPropagation(); // stop bubbling
});
```

## Event propagation
```mermaid
flowchart LR
    Window -->|capture| Document -->|capture| Parent -->|capture| Target
    Target -->|bubble| Parent -->|bubble| Document -->|bubble| Window
```
- **Capturing** goes top-down.
- **Bubbling** goes bottom-up (default).
- `addEventListener(type, fn, { capture: true })` for capture phase.

## Event delegation
Attach one listener to a parent and handle children via `event.target`.
```js
document.querySelector('#list').addEventListener('click', (e) => {
    if (e.target.matches('li')) {
        e.target.classList.toggle('done');
    }
});
```
This handles dynamically added elements efficiently.

## Forms
```js
const form = document.querySelector('#product-form');

form.addEventListener('submit', (e) => {
    e.preventDefault();
    const data = new FormData(form);
    const product = Object.fromEntries(data.entries());
    console.log(product);
});
```

## Validation
```js
const input = document.querySelector('#price');
if (!input.checkValidity()) {
    input.setCustomValidity('Price must be positive');
    input.reportValidity();
}
```

## Performance tips
- Batch DOM reads/writes.
- Use `DocumentFragment` for many insertions.
```js
const frag = document.createDocumentFragment();
items.forEach(i => {
    const li = document.createElement('li');
    li.textContent = i;
    frag.appendChild(li);
});
ul.appendChild(frag);
```
- Debounce high-frequency events (scroll, resize, input).

## Common Pitfalls
- Using `innerHTML` with untrusted input → XSS.
- Adding listeners repeatedly without removing them.
- Querying the DOM before it is ready (use `defer` or
  `DOMContentLoaded`).
- Layout thrashing (read/write interleaving).
- Forgetting `preventDefault()` on forms.

## Revision Points
1. The DOM is a tree; select with `querySelector(All)`.
2. Prefer `textContent` over `innerHTML` for safety.
3. Events capture then bubble; `event.target` vs `currentTarget`.
4. Event delegation handles dynamic children.
5. Batch insertions with `DocumentFragment`.

## Practice Exercises

1. **Basic — Add a list item.** Create an `li` with `document.createElement`, set its `textContent`, and `append` it to a `ul`. Expected: the new item appears at the end of the list.
2. **Intermediate — Event delegation.** Attach one `click` listener to the `ul` that toggles `.done` when `e.target.matches('li')`, then add a new `li` afterward. Expected: both existing and newly added items toggle.
3. **Challenge — Form to list.** On `submit`, call `preventDefault()`, build an object via `FormData`/`Object.fromEntries`, and render rows with a `DocumentFragment` (no `innerHTML`). Expected: the object is logged and new rows render safely.
