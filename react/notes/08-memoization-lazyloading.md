# 08 - Memoization & Lazy Loading (Performance)

## Overview
React re-renders components when state/props change. Performance tools help
avoid unnecessary work: `React.memo`, `useMemo`, `useCallback`, code splitting
with `React.lazy`, and virtualization for long lists.

## Why it matters
- Large apps can become sluggish with unnecessary re-renders.
- Bundle size affects initial load time.
- Smooth UX requires targeted optimization, not premature micro-tuning.

## Diagram — Where performance costs occur
```mermaid
flowchart TD
    Perf["Performance"] --> Render["Re-renders (React.memo, useMemo, useCallback)"]
    Perf --> Bundle["Bundle size (lazy, code splitting)"]
    Perf --> Lists["Long lists (virtualization)"]
    Perf --> Data["Data fetching (caching, pagination)"]
```

## `React.memo`
Memoizes a component; skips re-render if props are shallow-equal.
```jsx
const ProductCard = React.memo(function ProductCard({ product }) {
    console.log('render', product.id);
    return <h3>{product.name}</h3>;
});
```
- Useful for components re-rendered with unchanged props.
- Custom comparison:
```jsx
React.memo(ProductCard, (prev, next) => prev.product.id === next.product.id);
```

## `useMemo`
Memoizes an expensive **computed value**.
```jsx
const sorted = useMemo(
    () => [...products].sort((a, b) => a.price - b.price),
    [products]
);
```
Use only when the computation is genuinely expensive.

## `useCallback`
Memoizes a **function identity** so memoized children don't re-render.
```jsx
const handleDelete = useCallback(
    (id) => setItems(prev => prev.filter(i => i.id !== id)),
    []
);
```

### The memoization triangle
```mermaid
flowchart LR
    Parent -->|callback prop| Child["React.memo Child"]
    Parent -.->|useCallback| Stable["stable reference"]
    Stable --> Child
```
`React.memo` + `useCallback` work together: a stable function reference prevents
the child from re-rendering.

## When NOT to use
- Cheap computations (memoization overhead > benefit).
- Components that always receive new props.
- Values that change every render anyway.
- As a substitute for fixing poor component structure.

## Lazy loading & code splitting
Load code only when needed, reducing the initial bundle.
```jsx
import { lazy, Suspense } from 'react';

const Dashboard = lazy(() => import('./pages/Dashboard'));

function App() {
    return (
        <Suspense fallback={<p>Loading…</p>}>
            <Dashboard />
        </Suspense>
    );
}
```

### Route-based splitting
```jsx
const Products = lazy(() => import('./pages/Products'));
const ProductDetail = lazy(() => import('./pages/ProductDetail'));

<Routes>
    <Route path="/products" element={
        <Suspense fallback={<Spinner />}><Products /></Suspense>
    } />
</Routes>
```

### Splitting flow
```mermaid
flowchart LR
    Initial["Initial bundle (small)"] -->|navigate| Chunk["Lazy chunk fetched on demand"]
    Chunk --> Render
```

## Virtualizing long lists
Render only visible rows (react-window / react-virtualized).
```jsx
import { FixedSizeList } from 'react-window';

<FixedSizeList
    height={400}
    width={600}
    itemCount={items.length}
    itemSize={50}>
    {({ index, style }) => (
        <div style={style}>{items[index].name}</div>
    )}
</FixedSizeList>
```

## Measuring first
- React DevTools **Profiler** identifies slow components/renders.
- Lighthouse for bundle and load metrics.
- Optimize only measured hotspots.

## Common Pitfalls
- Wrapping everything in `React.memo` (overhead, no gain).
- `useCallback` with missing dependencies → stale closures.
- Memoizing values whose inputs change every render.
- Lazy-loading tiny components (extra requests).
- Ignoring list virtualization for thousands of rows.

## Revision Points
1. `React.memo` skips re-render on equal props.
2. `useMemo` memoizes values; `useCallback` memoizes functions.
3. Lazy + Suspense split bundles on demand.
4. Virtualize long lists.
5. Measure before optimizing.
