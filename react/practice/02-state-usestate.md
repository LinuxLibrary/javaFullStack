# 02 - State, useState & Component Lifecycle — Practice

Source: [02 - State, useState & Component Lifecycle](../notes/02-state-usestate.md)

## Practice Exercises

1. **Basic — Counter with step.** Build a `Counter` component with `count` state (initial `0`) and buttons for `+1`, `-1`, and `Reset`. Disable the decrement button when count is `0`.
   Expected: Clicking `+1` three times shows `3`; `Reset` returns to `0`; decrement is disabled at `0`.

2. **Intermediate — Controlled todo input.** Create a `TodoList` with `text` and `todos` state. On submit, add `{ id: Date.now(), text }` immutably and clear the input; ignore empty/whitespace input.
   Expected: New todos appear in the list with stable keys; the input clears after add; submitting blanks does nothing.

3. **Challenge — Editable profile form.** Build a form with grouped state `{ name, email }` using a single `handleChange` (`[e.target.name]`). Add a "Save snapshot" button that appends the current form to a `saved` list and a "Revert" button that resets to the last snapshot.
   Expected: Typing updates only the targeted field; saving appends an immutable copy; revert restores the last saved values.
