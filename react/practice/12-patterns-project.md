# 12 - React Patterns & Project Structure — Practice

Source: [12 - React Patterns & Project Structure](../notes/12-patterns-project.md)

## Practice Exercises

1. **Basic — Composition card.** Build a reusable `Card` component that accepts `title`, `children`, and an optional `footer` prop (slot). Render two different cards using the same component.
   Expected: Both cards share layout but show different content; no prop explosion or inheritance needed.

2. **Intermediate — Compound tabs.** Implement a compound `Tabs` component (`Tabs`, `Tabs.Tab`, `Tabs.Panel`) sharing active state via context. Make it keyboard-click selectable.
   Expected: Only the active panel renders; clicking a tab switches panels; state is implicit (no active prop drilled into each child).

3. **Challenge — Error boundary + lazy route.** Create an `ErrorBoundary` with a fallback UI and wrap a lazy-loaded `Dashboard` route in `<ErrorBoundary><Suspense fallback={<Spinner/>}>...</Suspense>`. Simulate a render error to confirm the fallback.
   Expected: Lazy route shows spinner then dashboard; a render error shows the fallback instead of a blank screen; non-render async errors are not caught by the boundary.
