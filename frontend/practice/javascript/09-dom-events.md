# 09 - DOM Manipulation & Events — Practice

Source: [09 - DOM Manipulation & Events](../../javascript/notes/09-dom-events.md)

## Practice Exercises

1. **Basic — Add a list item.** Create an `li` with `document.createElement`, set its `textContent`, and `append` it to a `ul`. Expected: the new item appears at the end of the list.
2. **Intermediate — Event delegation.** Attach one `click` listener to the `ul` that toggles `.done` when `e.target.matches('li')`, then add a new `li` afterward. Expected: both existing and newly added items toggle.
3. **Challenge — Form to list.** On `submit`, call `preventDefault()`, build an object via `FormData`/`Object.fromEntries`, and render rows with a `DocumentFragment` (no `innerHTML`). Expected: the object is logged and new rows render safely.
