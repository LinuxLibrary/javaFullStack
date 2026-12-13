# 03 - Hooks (useEffect, useRef, useContext, useReducer)

## Overview
Hooks let function components use state and lifecycle features. The core hooks
are `useState`, `useEffect`, `useRef`, `useContext`, and `useReducer`. Custom
hooks compose them into reusable logic.

## Rules of hooks
1. Call hooks only at the **top level** (not inside loops, conditions, or nested
   functions).
2. Call hooks only from **function components** or **custom hooks**.

These rules ensure a stable hook order between renders.

## Diagram — Hook execution order
```mermaid
flowchart LR
    Render1["Render 1: useState, useEffect"] --> Render2["Render 2: same order"]
    Render2 --> Render3["Render 3: same order"]
    Note["Order must be identical every render"]
```

## useEffect
Runs side effects after render. The dependency array controls when it runs.
```jsx
useEffect(() => {
    // runs after every render
});

useEffect(() => {
    // runs once on mount
}, []);

useEffect(() => {
    // runs when `userId` changes
}, [userId]);

useEffect(() => {
    const controller = new AbortController();
    fetch(`/api/users/${userId}`, { signal: controller.signal })
        .then(r => r.json())
        .then(setUser)
        .catch(() => {});
    return () => controller.abort();   // cleanup
}, [userId]);
```

### Effect lifecycle
```mermaid
flowchart TD
    Mount["Mount: run effect"] --> Update["Deps change: cleanup → run"]
    Update --> Unmount["Unmount: cleanup"]
```

### Common effect patterns
```jsx
// Event listener
useEffect(() => {
    const handler = () => setWidth(window.innerWidth);
    window.addEventListener('resize', handler);
    return () => window.removeEventListener('resize', handler);
}, []);

// Document title
useEffect(() => {
    document.title = `${count} clicks`;
}, [count]);
```

## useRef
Holds a mutable value that **does not trigger re-renders**. Also references DOM
elements.
```jsx
const inputRef = useRef(null);
const renderCount = useRef(0);
renderCount.current++;

const focus = () => inputRef.current.focus();

<input ref={inputRef} />
```

### useRef vs useState
| Aspect | `useRef` | `useState` |
|--------|----------|------------|
| Re-render | No | Yes |
| Persists | Across renders | Across renders |
| Use | DOM refs, timers, previous values | UI state |

## useContext
Shares values across the component tree without prop drilling.
```jsx
const ThemeContext = createContext('light');

function App() {
    return (
        <ThemeContext.Provider value="dark">
            <Toolbar />
        </ThemeContext.Provider>
    );
}

function Toolbar() {
    const theme = useContext(ThemeContext);
    return <div className={theme}>Toolbar</div>;
}
```

```mermaid
flowchart TD
    Provider["Provider (value)"] --> A[App]
    A --> B[Layout]
    B --> C[Toolbar]
    C -.->|useContext| Provider
```

## useReducer
For complex state logic with multiple transitions.
```jsx
const initialState = { count: 0 };

function reducer(state, action) {
    switch (action.type) {
        case 'inc': return { count: state.count + 1 };
        case 'dec': return { count: state.count - 1 };
        case 'reset': return initialState;
        default: throw new Error('Unknown action');
    }
}

function Counter() {
    const [state, dispatch] = useReducer(reducer, initialState);
    return (
        <>
            <p>{state.count}</p>
            <button onClick={() => dispatch({ type: 'inc' })}>+</button>
            <button onClick={() => dispatch({ type: 'reset' })}>Reset</button>
        </>
    );
}
```

### useState vs useReducer
| Use `useState` | Use `useReducer` |
|----------------|------------------|
| Simple, independent values | Complex, interrelated state |
| Few transitions | Many action types |
| Easy to read | Centralized, testable logic |

## useMemo & useCallback (brief)
See [08 - Memoization](08-memoization-lazyloading.md).

```jsx
const sorted = useMemo(() => [...items].sort(), [items]);
const handleClick = useCallback(() => doSomething(id), [id]);
```

## Common Pitfalls
- Missing dependencies in `useEffect` → stale data.
- Including unstable objects/functions in deps → infinite loops.
- Forgetting cleanup (timers, subscriptions, fetch).
- Mutating `ref.current` during render (do it in effects/handlers).
- Using context for high-frequency updates (re-renders all consumers).

## Revision Points
1. `useEffect` handles side effects; deps control re-runs.
2. Cleanup prevents leaks.
3. `useRef` persists values without re-rendering.
4. `useContext` avoids prop drilling.
5. `useReducer` centralizes complex state transitions.

## Practice Exercises

1. **Basic — Document title effect.** Build a `Counter` that updates `document.title` to `Count: N` using `useEffect` with `[count]` as the dependency. Add a cleanup that resets the title on unmount.
   Expected: The browser tab title changes on every increment; navigating away/unmounting restores the original title.

2. **Intermediate — Fetch with abort.** Create a `UserProfile` component that takes a `userId` prop, fetches `/api/users/${userId}` in `useEffect`, and stores result in state. Use an `AbortController` for cleanup and show loading/error states.
   Expected: Changing `userId` triggers a new fetch; rapid changes cancel previous requests (no stale data flashes).

3. **Challenge — useReducer cart.** Implement a cart with `useReducer` supporting `add`, `remove`, and `clear` actions. Use `useRef` to focus an "item name" input after each add.
   Expected: Dispatching actions updates the item list predictably; the input regains focus after add; `clear` returns to the initial state.
