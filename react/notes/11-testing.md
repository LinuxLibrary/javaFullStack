# 11 - Testing React Applications

## Overview
Testing React apps typically uses **Jest** (or **Vitest**) as the test runner
and **React Testing Library (RTL)** for rendering and interacting with
components the way a user would. Tests fall into three layers: **unit**,
**integration**, and **end-to-end (E2E)**. The guiding philosophy of RTL is:
*test behavior, not implementation.*

## Why it matters
- Tests catch regressions when refactoring and document intended behavior.
- RTL discourages brittle tests tied to component internals.
- Confident deploys require coverage of critical user flows.

---

## The testing pyramid
```mermaid
flowchart TD
    E2E["E2E (few) — Playwright / Cypress<br/>full app + real browser"]
    Integration["Integration (some) — RTL<br/>components + hooks together"]
    Unit["Unit (many) — Jest/Vitest<br/>pure functions, utils"]
    Unit --> Integration --> E2E
```
- **Unit**: pure functions, reducers, formatters — fast, many.
- **Integration**: a component with its children, hooks, and mocked API.
- **E2E**: real browser, real routing/network — slow, few, high confidence.

---

## Setup (Vite + Vitest + RTL)
```bash
npm i -D vitest @testing-library/react @testing-library/jest-dom \
         @testing-library/user-event jsdom
```
```js
// vitest.config.js
import { defineConfig } from 'vitest/config';
export default defineConfig({
  test: {
    environment: 'jsdom',
    setupFiles: './src/test/setup.js',
    globals: true,
  },
});
```
```js
// src/test/setup.js
import '@testing-library/jest-dom/vitest';
```

---

## Your first test
```jsx
// Counter.jsx
export function Counter() {
  const [n, setN] = useState(0);
  return (
    <div>
      <p>Count: {n}</p>
      <button onClick={() => setN(n + 1)}>Increment</button>
    </div>
  );
}
```
```jsx
// Counter.test.jsx
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { Counter } from './Counter';

test('increments when clicked', async () => {
  const user = userEvent.setup();
  render(<Counter />);

  expect(screen.getByText(/count: 0/i)).toBeInTheDocument();
  await user.click(screen.getByRole('button', { name: /increment/i }));
  expect(screen.getByText(/count: 1/i)).toBeInTheDocument();
});
```

```mermaid
sequenceDiagram
    participant T as Test
    participant R as React
    participant DOM
    T->>R: render(<Counter/>)
    R-->>DOM: mount
    T->>DOM: getByRole(button).click()
    DOM-->>R: onClick handler
    R-->>DOM: re-render "Count: 1"
    T->>DOM: assert text "Count: 1"
```

---

## Queries — how RTL finds elements
Prefer queries in this order (most user-like first):

| Query | Use for |
|-------|---------|
| `getByRole` | **best** — buttons, headings, links (accessible role) |
| `getByLabelText` | form fields |
| `getByPlaceholderText` | inputs without labels |
| `getByText` | visible text |
| `getByDisplayValue` | current input value |
| `getByTestId` | last resort, non-user-visible |

Variants:
- `getBy*` → throws if not found (sync).
- `queryBy*` → returns `null` if absent (use to assert absence).
- `findBy*` → async, waits (promise) — for data loading.
- `getAllBy*` / `queryAllBy*` / `findAllBy*` → multiple.

```js
screen.getByRole('heading', { level: 1, name: /welcome/i });
screen.queryByText(/error/i);              // null when absent
await screen.findByText(/loaded/i);        // waits for async UI
```

---

## User interactions
Use `user-event` over `fireEvent` — it simulates real browser behavior
(focus, typing, click sequences).

```js
const user = userEvent.setup();
await user.type(screen.getByLabelText(/email/i), 'a@b.com');
await user.click(screen.getByRole('button', { name: /submit/i }));
await user.selectOptions(screen.getByRole('combobox'), 'admin');
await user.clear(screen.getByLabelText(/name/i));
```

---

## Testing async behavior
```jsx
test('shows fetched user', async () => {
  render(<UserProfile id={1} />);
  expect(screen.getByText(/loading/i)).toBeInTheDocument();
  expect(await screen.findByText(/alice/i)).toBeInTheDocument();
});
```
`findBy*` retries until the element appears or times out (default 1s).

---

## Mocking the network with MSW
**Mock Service Worker** intercepts `fetch`/XHR at the network level — tests use
real code paths without mocking `fetch` directly.

```js
// test/server.js
import { setupServer } from 'msw/node';
import { http, HttpResponse } from 'msw';

export const server = setupServer(
  http.get('/api/user/1', () =>
    HttpResponse.json({ id: 1, name: 'Alice' }))
);

// setup.js
beforeAll(() => server.listen());
afterEach(() => server.resetHandlers());
afterAll(() => server.close());
```
Override per-test:
```js
server.use(http.get('/api/user/1', () => HttpResponse.json({}, { status: 500 })));
```

---

## Testing hooks & context
Render hooks via a test component or `renderHook`:
```jsx
import { renderHook, act } from '@testing-library/react';

test('useCounter increments', () => {
  const { result } = renderHook(() => useCounter());
  act(() => result.current.increment());
  expect(result.current.count).toBe(1);
});
```
Wrap components needing context in the provider:
```jsx
render(
  <ThemeProvider value="dark"><Button /></ThemeProvider>
);
```

---

## Snapshot testing (use sparingly)
```jsx
const { asFragment } = render(<Badge label="New" />);
expect(asFragment()).toMatchSnapshot();
```
Snapshots catch unintended markup changes but become noise if overused — prefer
behavioral assertions.

---

## What to test (RTL philosophy)
- **Do** test what the user sees and does (text, roles, interactions).
- **Don't** test internal state, component instances, or implementation details.
- **Do** assert on accessible roles/labels — this doubles as an a11y check.
- **Don't** rely on class names or DOM structure.

```mermaid
flowchart LR
    Good["Query by role/label/text"] --> Behavior["Assert visible behavior"]
    Bad["Query by className / testId"] --> Brittle["Breaks on refactor"]
```

---

## Coverage & CI
```bash
npx vitest run --coverage
```
- Coverage is a guide, not a goal; 100% coverage can still miss bugs.
- Run tests in CI on every push; fail the build on failure.
- Keep tests fast and isolated; reset mocks between tests.

## Common Pitfalls
- Using `getByTestId` everywhere instead of accessible queries.
- Not wrapping state updates in `act()` (warnings/flakiness).
- Asserting immediately on async UI (use `findBy*`).
- Over-mocking — tests pass but real integration fails.
- Snapshot tests accepted blindly on failure.
- Cleaning up timers/listeners between tests.
- Testing implementation (state values) instead of behavior.

## Revision Points
1. RTL tests behavior; query by role/label/text first.
2. `getBy` (throw), `queryBy` (null), `findBy` (async wait).
3. Use `user-event` for realistic interactions.
4. Mock the network at the boundary (MSW), not `fetch` internals.
5. Test hooks with `renderHook` + `act`.
6. Balance unit/integration/E2E; run tests in CI.

## Practice Exercises

1. **Basic — Counter test.** Write a React Testing Library test for a `Counter` component that asserts initial "Count: 0" and clicks the Increment button using `user-event`.
   Expected: The test passes and verifies "Count: 1" appears after click; queries use `getByRole`/`getByText`.

2. **Intermediate — Async fetch test.** Test a `UserProfile` component that loads a user on mount. Use `findByText` to await the rendered name and `queryByText` to assert the loading state disappears.
   Expected: Test waits for async render without manual timers; loading and loaded states are both asserted.

3. **Challenge — Form submission with MSW.** Test a signup form: type invalid input and assert validation errors, then type valid input, submit, and assert the success message. Mock the POST endpoint with MSW.
   Expected: Validation errors appear for bad input; a valid submit triggers the mocked request and renders the success UI; no real network call is made.
