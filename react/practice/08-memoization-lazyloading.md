# 08 - Memoization & Lazy Loading (Performance) — Practice

Source: [08 - Memoization & Lazy Loading (Performance)](../notes/08-memoization-lazyloading.md)

## Practice Exercises

1. **Basic — Memoized list item.** Create a `ProductRow` wrapped in `React.memo` that logs renders. Render a list and a separate counter state in the parent; update the counter.
   Expected: Clicking the counter re-renders the parent but `ProductRow` logs do not fire for unchanged items.

2. **Intermediate — useMemo + useCallback.** Build a product list with a text filter. Memoize the filtered/sorted result with `useMemo` and pass a stable `onDelete` handler via `useCallback` to memoized rows.
   Expected: Typing in an unrelated input does not recompute the filtered list; deleting removes a row without re-rendering other memoized rows.

3. **Challenge — Route-based lazy loading.** Lazy-load `Dashboard` and `Settings` pages with `React.lazy` and wrap routes in `Suspense` with a fallback spinner. Verify the initial bundle excludes the lazy chunks.
   Expected: Navigating to a lazy route shows the fallback then the page; network tab shows the chunk fetched on demand.
