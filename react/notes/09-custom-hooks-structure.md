# 09 - Custom Hooks & Project Structure

## Overview
Custom hooks extract reusable stateful logic from components. A custom hook is
just a function starting with `use` that can call other hooks. Combined with a
clear folder structure, they keep components small and testable.

## Why it matters
- Avoids duplicating fetch/state logic across components.
- Separates concerns (UI vs logic).
- Easier testing and reuse.

## Anatomy of a custom hook
```jsx
import { useState, useEffect } from 'react';

export function useFetch(url) {
    const [data, setData] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        const controller = new AbortController();
        setLoading(true);

        fetch(url, { signal: controller.signal })
            .then(res => {
                if (!res.ok) throw new Error(`HTTP ${res.status}`);
                return res.json();
            })
            .then(setData)
            .catch(err => {
                if (err.name !== 'AbortError') setError(err.message);
            })
            .finally(() => setLoading(false));

        return () => controller.abort();
    }, [url]);

    return { data, loading, error };
}
```
```jsx
function Products() {
    const { data, loading, error } = useFetch('/api/products');

    if (loading) return <p>Loading…</p>;
    if (error) return <p>Error: {error}</p>;
    return <ul>{data.map(p => <li key={p.id}>{p.name}</li>)}</ul>;
}
```

## Common custom hooks
### `useLocalStorage`
```jsx
function useLocalStorage(key, initial) {
    const [value, setValue] = useState(() => {
        const stored = localStorage.getItem(key);
        return stored ? JSON.parse(stored) : initial;
    });

    useEffect(() => {
        localStorage.setItem(key, JSON.stringify(value));
    }, [key, value]);

    return [value, setValue];
}
```

### `useDebounce`
```jsx
function useDebounce(value, delay = 400) {
    const [debounced, setDebounced] = useState(value);

    useEffect(() => {
        const id = setTimeout(() => setDebounced(value), delay);
        return () => clearTimeout(id);
    }, [value, delay]);

    return debounced;
}
```

### `useToggle`
```jsx
function useToggle(initial = false) {
    const [on, setOn] = useState(initial);
    const toggle = useCallback(() => setOn(v => !v), []);
    return [on, toggle];
}
```

### `useMediaQuery`
```jsx
function useMediaQuery(query) {
    const [matches, setMatches] = useState(
        () => window.matchMedia(query).matches
    );

    useEffect(() => {
        const mql = window.matchMedia(query);
        const handler = e => setMatches(e.matches);
        mql.addEventListener('change', handler);
        return () => mql.removeEventListener('change', handler);
    }, [query]);

    return matches;
}
```

## Rules for custom hooks
- Name starts with `use`.
- Only call hooks at the top level.
- Return primitives, tuples, or objects — keep the API small.
- Do not share state between callers (each hook call gets its own state)
  unless you deliberately use context.

## Diagram — Hook composition
```mermaid
flowchart TD
    Component --> useProducts
    useProducts --> useFetch
    useProducts --> useMemo
    useFetch --> useState
    useFetch --> useEffect
```

## Suggested project structure
```
src/
├── app/                 # store, providers, router
├── components/          # reusable UI (Button, Modal)
│   └── ui/
├── features/            # feature folders
│   ├── auth/
│   │   ├── AuthContext.jsx
│   │   ├── useAuth.js
│   │   └── components/
│   └── products/
│       ├── productsSlice.js
│       ├── ProductList.jsx
│       └── useProducts.js
├── hooks/               # shared custom hooks
│   ├── useFetch.js
│   └── useDebounce.js
├── services/            # API clients
├── pages/               # route-level components
├── utils/               # pure helpers
└── main.jsx
```

## Feature-based vs type-based
| Structure | When |
|-----------|------|
| Feature-based | Scales well, cohesive |
| Type-based (`components/`, `hooks/`) | Small apps |
| Hybrid | Common in real projects |

## Testing custom hooks
- Use `@testing-library/react` `renderHook`.
```jsx
import { renderHook, act } from '@testing-library/react';
import { useToggle } from './useToggle';

test('toggles', () => {
    const { result } = renderHook(() => useToggle());
    act(() => result.current[1]());
    expect(result.current[0]).toBe(true);
});
```

## Common Pitfalls
- Naming a custom hook without `use` (lint misses rule violations).
- Over-abstracting trivial logic.
- Returning new objects/functions without memoization when consumers rely on
  identity.
- Side effects in render instead of `useEffect`.

## Revision Points
1. Custom hooks = reusable stateful logic (prefix `use`).
2. They compose built-in hooks.
3. Each call has isolated state.
4. Keep them focused and well-named.
5. Organize by feature for scalability.

## Practice Exercises

1. **Basic — `useToggle` hook.** Extract a `useToggle(initial = false)` hook returning `[on, toggle]`. Use it in a component to show/hide a details panel.
   Expected: Clicking the button toggles the panel; each component using the hook has its own independent state.

2. **Intermediate — `useFetch` hook.** Build a `useFetch(url)` hook that returns `{ data, loading, error }` and cancels in-flight requests with `AbortController`. Use it in a `Products` page.
   Expected: Products render on success; switching URLs cancels the previous request; errors are exposed to the component.

3. **Challenge — `useDebounce` search.** Create a `useDebounce(value, delay)` hook and use it to debounce a search input before calling `useFetch(`/api/products?q=${debounced}`)`. Structure the code in `hooks/` and `features/products/`.
   Expected: Typing does not fire a request per keystroke; the request fires after the delay; results match the final query.
