# 09 - Custom Hooks & Project Structure — Practice

Source: [09 - Custom Hooks & Project Structure](../notes/09-custom-hooks-structure.md)

## Practice Exercises

1. **Basic — `useToggle` hook.** Extract a `useToggle(initial = false)` hook returning `[on, toggle]`. Use it in a component to show/hide a details panel.
   Expected: Clicking the button toggles the panel; each component using the hook has its own independent state.

2. **Intermediate — `useFetch` hook.** Build a `useFetch(url)` hook that returns `{ data, loading, error }` and cancels in-flight requests with `AbortController`. Use it in a `Products` page.
   Expected: Products render on success; switching URLs cancels the previous request; errors are exposed to the component.

3. **Challenge — `useDebounce` search.** Create a `useDebounce(value, delay)` hook and use it to debounce a search input before calling `useFetch(`/api/products?q=${debounced}`)`. Structure the code in `hooks/` and `features/products/`.
   Expected: Typing does not fire a request per keystroke; the request fires after the delay; results match the final query.
