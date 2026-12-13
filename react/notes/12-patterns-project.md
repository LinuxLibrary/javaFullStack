# 12 - React Patterns & Project Structure

## Overview
As React apps grow, structure and reusable patterns matter more than any single
API. This note covers **recommended project structure**, **component patterns**
(compound components, render props, HOCs, controlled/uncontrolled, composition),
**data flow**, **performance patterns**, and **error boundaries** — the glue
that turns hooks and components into maintainable applications.

## Why it matters
- Good structure keeps large codebases navigable and scalable.
- Patterns make components flexible and reusable without prop explosion.
- Error boundaries and suspense prevent whole-app crashes and jank.

---

## Project structure (feature-first)
```text
src/
  app/                 # app shell, providers, router
    App.jsx
    providers.jsx
    router.jsx
  features/
    auth/
      api.js
      components/
      hooks/
      authSlice.js
    products/
      api.js
      components/
      hooks/
      productsSlice.js
  components/          # shared, generic UI (Button, Modal, Spinner)
  hooks/               # shared hooks (useDebounce, useFetch)
  lib/                 # utilities, formatters, config
  services/            # API clients
  styles/
  main.jsx
```

```mermaid
flowchart TD
    App["app/ (shell, providers)"] --> Features["features/<br/>(self-contained)"]
    Features --> Shared["components/ hooks/ lib/"]
    Features -->|api| Services["services/"]
```
Guidelines:
- **Feature-first**: co-locate a feature's components, hooks, API, and state.
- **Shared vs feature**: only truly reusable UI lives in `components/`.
- **One concern per file**; keep `index.js` barrels thin.
- **Absolute imports** (`@/features/...`) reduce `../../../`.

---

## Composition over inheritance
React has no template inheritance; compose via `children` and props:

```jsx
function Card({ children, footer }) {
  return (
    <div className="card">
      <div className="card-body">{children}</div>
      {footer && <div className="card-footer">{footer}</div>}
    </div>
  );
}

<Card footer={<button>Save</button>}>
  <h2>Title</h2>
  <p>Body</p>
</Card>
```

### Layout/slot pattern
```jsx
function Layout({ header, sidebar, children }) {
  return (
    <div className="layout">
      <header>{header}</header>
      <aside>{sidebar}</aside>
      <main>{children}</main>
    </div>
  );
}
```

---

## Compound components
A set of components that share implicit state via context — expressive,
flexible APIs (like `<Tabs><Tab/></Tabs>`).

```jsx
const TabsCtx = createContext(null);

function Tabs({ children, defaultValue }) {
  const [active, setActive] = useState(defaultValue);
  return (
    <TabsCtx.Provider value={{ active, setActive }}>
      <div className="tabs">{children}</div>
    </TabsCtx.Provider>
  );
}

function Tab({ value, children }) {
  const { active, setActive } = useContext(TabsCtx);
  return (
    <button role="tab" aria-selected={active === value}
            onClick={() => setActive(value)}>{children}</button>
  );
}

function Panel({ value, children }) {
  const { active } = useContext(TabsCtx);
  return active === value ? <div role="tabpanel">{children}</div> : null;
}

Tabs.Tab = Tab;
Tabs.Panel = Panel;
```
```mermaid
classDiagram
    class Tabs {
      +Provider context
    }
    class Tab {
      +reads active
      +sets active
    }
    class Panel {
      +conditionally renders
    }
    Tabs --> Tab
    Tabs --> Panel
```

---

## Render props & children-as-function
Share logic by passing a function that receives state:
```jsx
function MouseTracker({ render }) {
  const [pos, setPos] = useState({ x: 0, y: 0 });
  return (
    <div onMouseMove={(e) => setPos({ x: e.clientX, y: e.clientY })}>
      {render(pos)}
    </div>
  );
}

<MouseTracker render={({ x, y }) => <p>{x}, {y}</p>} />
```
Modern React often prefers **custom hooks** over render props for logic reuse,
but render props remain useful for flexible rendering decisions.

---

## Higher-Order Components (HOC)
A function that takes a component and returns an enhanced one:
```jsx
function withAuth(Component) {
  return function Authed(props) {
    const user = useAuth();
    if (!user) return <Navigate to="/login" />;
    return <Component {...props} user={user} />;
  };
}

const Dashboard = withAuth(RealDashboard);
```
Common uses: auth guards, analytics, theming. HOCs are less common now (hooks
cover most needs) but appear in libraries.

---

## Controlled vs uncontrolled reusable components
Design components that support both:
```jsx
function Toggle({ value, defaultValue = false, onChange }) {
  const [internal, setInternal] = useState(defaultValue);
  const isControlled = value !== undefined;
  const on = isControlled ? value : internal;

  function toggle() {
    if (!isControlled) setInternal(!on);
    onChange?.(!on);
  }
  return <button aria-pressed={on} onClick={toggle}>{on ? 'On' : 'Off'}</button>;
}
```

---

## Data flow & state location
```mermaid
flowchart TD
    Local["Local state (useState)"] --> Lift["Lift when siblings share"]
    Lift --> Context["Context for cross-cutting (theme, auth)"]
    Context --> Global["Global store (Redux/Zustand) for app-wide"]
    Server["Server state (React Query/SWR)"] --> Cache["Cache, refetch, dedupe"]
```
Rules of thumb:
- Keep state **as local as possible**; lift only when shared.
- Use **context** for low-frequency, cross-cutting values (theme, auth, i18n).
- Use a **store** for complex, frequently-updated global state.
- Use **React Query/SWR** for server data (don't hand-roll caching).

---

## Performance patterns
- `React.memo` — skip re-render if props unchanged (use with care).
- `useMemo` / `useCallback` — stabilize expensive values/callbacks.
- Code splitting — `React.lazy` + `Suspense` per route/heavy component.
- Virtualize long lists (`react-window`, `react-virtual`).
- Keys — stable, unique IDs (not array index) for lists.
- Avoid inline object/array props that break memoization.
- Profile with React DevTools Profiler before optimizing.

```mermaid
flowchart LR
    Measure["Profile (DevTools)"] --> Find["Find slow renders"]
    Find --> Memo["memo / useMemo / useCallback"]
    Memo --> Split["lazy + Suspense / virtualization"]
    Split --> Recheck["Re-measure"]
```

---

## Error boundaries
Catch render errors in a subtree and show a fallback instead of a blank screen.
Must be a **class component** (or a library like `react-error-boundary`):

```jsx
class ErrorBoundary extends React.Component {
  state = { hasError: false };
  static getDerivedStateFromError() { return { hasError: true }; }
  componentDidCatch(error, info) { logError(error, info); }
  render() {
    return this.state.hasError
      ? <h2>Something went wrong.</h2>
      : this.props.children;
  }
}

<ErrorBoundary><Dashboard /></ErrorBoundary>
```
Error boundaries catch errors in **rendering, lifecycle, constructors** — not in
event handlers or async code (handle those with try/catch).

---

## Suspense & lazy loading
```jsx
const Dashboard = React.lazy(() => import('./Dashboard'));

<Suspense fallback={<Spinner />}>
  <Dashboard />
</Suspense>
```
Suspense also coordinates data fetching in frameworks (React Query/Next.js).

---

## Common Pitfalls
- Prop drilling deep instead of using composition/context.
- Putting everything in global state (over-centralization).
- Hand-rolling server-state caching instead of React Query/SWR.
- Using array index as `key` in dynamic lists.
- One giant component instead of feature-sliced files.
- Optimizing prematurely (memo everywhere) instead of profiling.
- Expecting error boundaries to catch event-handler/async errors.
- Circular imports from barrel files.

## Revision Points
1. Feature-first structure; shared UI only in `components/`.
2. Compose with `children`/slots instead of inheritance.
3. Compound components share state via context for flexible APIs.
4. Custom hooks replace most HOCs/render props for logic reuse.
5. Keep state local; lift/context/store only as needed.
6. Profile before memoizing; code-split with `lazy` + `Suspense`.
7. Error boundaries catch render errors, not async/handler errors.

## Practice Exercises

1. **Basic — Composition card.** Build a reusable `Card` component that accepts `title`, `children`, and an optional `footer` prop (slot). Render two different cards using the same component.
   Expected: Both cards share layout but show different content; no prop explosion or inheritance needed.

2. **Intermediate — Compound tabs.** Implement a compound `Tabs` component (`Tabs`, `Tabs.Tab`, `Tabs.Panel`) sharing active state via context. Make it keyboard-click selectable.
   Expected: Only the active panel renders; clicking a tab switches panels; state is implicit (no active prop drilled into each child).

3. **Challenge — Error boundary + lazy route.** Create an `ErrorBoundary` with a fallback UI and wrap a lazy-loaded `Dashboard` route in `<ErrorBoundary><Suspense fallback={<Spinner/>}>...</Suspense>`. Simulate a render error to confirm the fallback.
   Expected: Lazy route shows spinner then dashboard; a render error shows the fallback instead of a blank screen; non-render async errors are not caught by the boundary.
