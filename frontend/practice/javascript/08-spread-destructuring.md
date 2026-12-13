# 🧠 JavaScript Notes: Spread, Destructuring, Rest & Scoping — Practice

Source: [🧠 JavaScript Notes: Spread, Destructuring, Rest & Scoping](../../javascript/notes/08-spread-destructuring.md)

## Practice Exercises

1. **Basic — Merge and override.** Spread `personalData` and `professionalData` into one object, then set `mobile` with spread. Expected output: `"9999999999"`, and the original objects are unchanged.
2. **Intermediate — Destructure the rest.** Extract `role` and collect the remaining keys into `profile`, then mutate a nested object through the copy. Expected: `profile.name` exists and the nested object is still shared (shallow copy).
3. **Challenge — Immutable list update.** Given an array of todo objects, replace one item by `id` with `{ ...item, done: true }` via `map`, then append a new item immutably. Expected: a new array with the update while the original array stays untouched.
