# 06 - React Context (Auth & Theme State)

## Overview
Context lets you share state across the component tree **without prop
drilling**. It is ideal for low-frequency, app-wide values: current user, theme,
locale, feature flags. For complex, high-frequency state, prefer a state library.

## Diagram — Prop drilling vs Context
```mermaid
flowchart TD
    subgraph Drilling["Prop drilling"]
        A1[App] -->|user| B1[Layout] -->|user| C1[Sidebar] -->|user| D1[Avatar]
    end
    subgraph Ctx["Context"]
        P["UserProvider (value)"] -.-> D2[Avatar via useContext]
    end
```

## Why it matters
- Removes prop-drilling chains.
- Centralizes auth/theme state.
- Simple, built-in (no dependency).

## Creating a context + hook
```jsx
// contexts/AuthContext.jsx
import { createContext, useContext, useState } from 'react';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
    const [user, setUser] = useState(null);

    const login = async (email, password) => {
        const res = await fetch('/api/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password }),
        });
        if (!res.ok) throw new Error('Invalid credentials');
        const data = await res.json();
        localStorage.setItem('token', data.token);
        setUser(data.user);
    };

    const logout = () => {
        localStorage.removeItem('token');
        setUser(null);
    };

    return (
        <AuthContext.Provider value={{ user, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
}

export function useAuth() {
    const ctx = useContext(AuthContext);
    if (!ctx) throw new Error('useAuth must be used within AuthProvider');
    return ctx;
}
```

## Providing at the root
```jsx
// main.jsx
<AuthProvider>
    <BrowserRouter>
        <App />
    </BrowserRouter>
</AuthProvider>
```

## Consuming in components
```jsx
function Navbar() {
    const { user, logout } = useAuth();
    return (
        <nav>
            {user ? (
                <>
                    <span>{user.name}</span>
                    <button onClick={logout}>Logout</button>
                </>
            ) : (
                <a href="/login">Login</a>
            )}
        </nav>
    );
}
```

## Theme context
```jsx
const ThemeContext = createContext();

function ThemeProvider({ children }) {
    const [theme, setTheme] = useState('light');
    const toggle = () => setTheme(t => (t === 'light' ? 'dark' : 'light'));

    useEffect(() => {
        document.documentElement.dataset.theme = theme;
    }, [theme]);

    return (
        <ThemeContext.Provider value={{ theme, toggle }}>
            {children}
        </ThemeContext.Provider>
    );
}
```

## Combining providers
```jsx
<AuthProvider>
    <ThemeProvider>
        <CartProvider>
            <App />
        </CartProvider>
    </ThemeProvider>
</AuthProvider>
```
Extract a single `AppProviders` component to keep `main.jsx` clean.

## Context + performance
```mermaid
flowchart TD
    Provider["Provider value changes"] --> All["ALL consumers re-render"]
    All --> Perf["Split contexts / memoize value"]
```
- Any consumer re-renders when the context value changes.
- Split unrelated contexts (auth vs theme).
- Memoize the value to avoid new object identity each render:
```jsx
const value = useMemo(() => ({ user, login, logout }), [user]);
```

## Context vs Redux
| Aspect | Context | Redux |
|--------|---------|-------|
| Setup | Built-in | Library |
| Use case | Low-frequency global state | Complex, frequent updates |
| DevTools | No | Yes |
| Middleware | No | Yes (thunks, sagas) |
| Performance | Coarse re-renders | Fine-grained selectors |

## Common Pitfalls
- Overusing context for rapidly changing state.
- Recreating the value object every render (memoize it).
- Missing a default/guard in `useContext`.
- Forgetting to wrap components with the provider.
- Using context as a full state-management replacement for large apps.

## Revision Points
1. Context avoids prop drilling.
2. `createContext` + `Provider` + `useContext`.
3. Custom hook wraps context access with a guard.
4. Memoize the provider value.
5. Use Redux for complex/frequent state.

## Practice Exercises

1. **Basic — Theme toggle context.** Create a `ThemeContext` with `theme` (`"light"|"dark"`) and `toggle`. Provide it at the root and consume it in a `Toolbar` to switch class names and button label.
   Expected: Clicking toggle updates every consuming component; no prop drilling through intermediate components.

2. **Intermediate — Auth context hook.** Implement `AuthProvider` exposing `{ user, login, logout }` and a `useAuth()` hook that throws if used outside the provider. Show the user's name and a Logout button in `Navbar` when logged in.
   Expected: Logging in updates the navbar immediately; logging out clears the user; misuse outside provider throws a clear error.

3. **Challenge — Combined providers with memoized value.** Build an app wrapped in `AuthProvider` and `ThemeProvider` (extract `AppProviders`). Memoize each provider's value with `useMemo` and protect a `/profile` route so it reads the user from context.
   Expected: Profile shows the authenticated user; unauthenticated access is blocked; provider values keep stable references when unrelated state doesn't change.
