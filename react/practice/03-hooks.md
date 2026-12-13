# 03 - Hooks (useEffect, useRef, useContext, useReducer) — Practice

Source: [03 - Hooks (useEffect, useRef, useContext, useReducer)](../notes/03-hooks.md)

## Practice Exercises

1. **Basic — Document title effect.** Build a `Counter` that updates `document.title` to `Count: N` using `useEffect` with `[count]` as the dependency. Add a cleanup that resets the title on unmount.
   Expected: The browser tab title changes on every increment; navigating away/unmounting restores the original title.

2. **Intermediate — Fetch with abort.** Create a `UserProfile` component that takes a `userId` prop, fetches `/api/users/${userId}` in `useEffect`, and stores result in state. Use an `AbortController` for cleanup and show loading/error states.
   Expected: Changing `userId` triggers a new fetch; rapid changes cancel previous requests (no stale data flashes).

3. **Challenge — useReducer cart.** Implement a cart with `useReducer` supporting `add`, `remove`, and `clear` actions. Use `useRef` to focus an "item name" input after each add.
   Expected: Dispatching actions updates the item list predictably; the input regains focus after add; `clear` returns to the initial state.
