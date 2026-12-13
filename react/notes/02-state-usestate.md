# 02 - State, useState & Component Lifecycle

## Overview
**State** is data that changes over time and triggers re-renders. In function
components, state is managed with the `useState` hook. Understanding state
updates and lifecycle is central to React.

## Why it matters
- UI must react to user input, fetched data, and timers.
- Incorrect state updates cause stale data and bugs.
- Hooks replaced class lifecycle methods in modern React.

## Diagram — State update → re-render
```mermaid
flowchart LR
    Event["User event / async result"] --> Set["setState(newValue)"]
    Set --> Rerender["Component re-renders"]
    Rerender --> UI["Updated UI"]
```

## useState
```jsx
import { useState } from 'react';

function Counter() {
    const [count, setCount] = useState(0);

    return (
        <div>
            <p>Count: {count}</p>
            <button onClick={() => setCount(count + 1)}>+1</button>
        </div>
    );
}
```

### State is immutable
Never mutate state directly; always return a new value.
```jsx
// ❌ mutates
items.push(newItem);
setItems(items);

// ✅ new array
setItems(prev => [...prev, newItem]);

// ✅ new object
setUser(prev => ({ ...prev, name: 'New' }));
```

### Functional updates
When the next state depends on the previous, use an updater function.
```jsx
setCount(prev => prev + 1);
setCount(prev => prev + 1);   // both apply correctly
```

## Multiple state values
```jsx
const [name, setName] = useState('');
const [age, setAge] = useState(0);
const [loading, setLoading] = useState(false);
```

Or group related state:
```jsx
const [form, setForm] = useState({ name: '', email: '' });

function handleChange(e) {
    setForm(prev => ({ ...prev, [e.target.name]: e.target.value }));
}
```

## Lazy initial state
```jsx
const [data, setData] = useState(() => heavyComputation());
```
The function runs only on the first render.

## Controlled inputs
```jsx
function SearchBox() {
    const [query, setQuery] = useState('');

    return (
        <input
            value={query}
            onChange={e => setQuery(e.target.value)}
            placeholder="Search"
        />
    );
}
```

## Batching
React batches multiple state updates in event handlers into one re-render for
performance (React 18+ batches everywhere, including async).

## Class lifecycle vs hooks (conceptual mapping)
| Class lifecycle | Hooks equivalent |
|-----------------|------------------|
| `constructor` / initial state | `useState(initial)` |
| `componentDidMount` | `useEffect(() => {...}, [])` |
| `componentDidUpdate` | `useEffect(() => {...}, [deps])` |
| `componentWillUnmount` | cleanup in `useEffect` |
| `shouldComponentUpdate` | `React.memo` / `useMemo` |

## `useEffect` for lifecycle
```jsx
import { useState, useEffect } from 'react';

function Clock() {
    const [time, setTime] = useState(new Date());

    useEffect(() => {
        const id = setInterval(() => setTime(new Date()), 1000);
        return () => clearInterval(id);   // cleanup on unmount
    }, []);                               // run once

    return <p>{time.toLocaleTimeString()}</p>;
}
```

## Rendering lists with state
```jsx
function TodoList() {
    const [todos, setTodos] = useState([]);
    const [text, setText] = useState('');

    const add = () => {
        if (!text.trim()) return;
        setTodos(prev => [...prev, { id: Date.now(), text }]);
        setText('');
    };

    return (
        <div>
            <input value={text} onChange={e => setText(e.target.value)} />
            <button onClick={add}>Add</button>
            <ul>
                {todos.map(t => <li key={t.id}>{t.text}</li>)}
            </ul>
        </div>
    );
}
```

## State update rules
```mermaid
flowchart TD
    A["Same value setState?"] -->|React may skip re-render| B["Object.is comparison"]
    C["New object/array?"] --> D["Re-render"]
    E["Functional update?"] --> F["Correct for dependent updates"]
```

## Common Pitfalls
- Mutating state objects/arrays in place.
- Reading state immediately after `setState` (it is async in timing).
- Using state for derived values that should be computed.
- Missing `key` when rendering lists.
- Infinite loops from `useEffect` with changing dependencies.

## Revision Points
1. `useState` returns `[value, setter]`.
2. State is immutable — create new objects/arrays.
3. Use functional updates for dependent changes.
4. State updates trigger re-renders (batched).
5. Keep state minimal and derive the rest.
