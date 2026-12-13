# 10 - Forms in React

## Overview
React forms can be **controlled** (React state is the source of truth),
**uncontrolled** (the DOM holds state, read via refs), or a hybrid. Choosing the
right approach, validating input, and handling submission cleanly are core
skills. This note covers controlled inputs, uncontrolled inputs, validation,
file uploads, and form libraries.

## Why it matters
- Forms are where users push data into your app — the highest-risk surface.
- Controlled vs uncontrolled affects performance and code complexity.
- Validation and accessibility determine whether forms are usable.

---

## Controlled components
The input's `value` comes from state and changes go through `onChange` —
React is the single source of truth.

```jsx
function LoginForm() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');

  function handleSubmit(e) {
    e.preventDefault();              // stop full-page reload
    console.log({ email, password });
  }

  return (
    <form onSubmit={handleSubmit}>
      <label htmlFor="email">Email</label>
      <input id="email" type="email"
             value={email}
             onChange={(e) => setEmail(e.target.value)} />

      <label htmlFor="password">Password</label>
      <input id="password" type="password"
             value={password}
             onChange={(e) => setPassword(e.target.value)} />

      <button type="submit">Log in</button>
    </form>
  );
}
```

```mermaid
flowchart LR
    User["User types"] --> Event["onChange event"]
    Event --> Set["setState(newValue)"]
    Set --> Render["Re-render with value"]
    Render --> Input["input shows state"]
    Input -.-> User
```

**Pros:** instant validation, conditional UI, easy reset, full control.
**Cons:** a re-render per keystroke; more boilerplate for many fields.

### One state object for many fields
```jsx
const [form, setForm] = useState({ name: '', email: '' });

function handleChange(e) {
  const { name, value, type, checked } = e.target;
  setForm((prev) => ({
    ...prev,
    [name]: type === 'checkbox' ? checked : value,
  }));
}
```
Use the `name` attribute to key the updates — avoids a handler per field.

---

## Uncontrolled components
The DOM owns the value; read it with a `ref` on submit. Good for simple forms,
file inputs, and integrating non-React libraries.

```jsx
function SearchForm({ onSearch }) {
  const inputRef = useRef(null);

  function handleSubmit(e) {
    e.preventDefault();
    onSearch(inputRef.current.value);
  }

  return (
    <form onSubmit={handleSubmit}>
      <input ref={inputRef} type="search" defaultValue="react" />
      <button type="submit">Search</button>
    </form>
  );
}
```
- Use `defaultValue` / `defaultChecked` (not `value`/`checked`).
- Fewer re-renders; less control over live validation.

### Controlled vs uncontrolled
| Aspect | Controlled | Uncontrolled |
|--------|-----------|--------------|
| Source of truth | React state | DOM |
| Re-renders | every change | on demand |
| Live validation | easy | harder |
| File inputs | must use uncontrolled | natural |
| Best for | dynamic/interdependent fields | simple forms, files |

---

## Validation
Client-side validation improves UX; **always re-validate on the server** (never
trust the client).

```jsx
function Signup() {
  const [email, setEmail] = useState('');
  const [error, setError] = useState('');

  function validate(v) {
    return /^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(v) ? '' : 'Invalid email';
  }

  function handleSubmit(e) {
    e.preventDefault();
    const msg = validate(email);
    setError(msg);
    if (msg) return;
    // submit…
  }

  return (
    <form onSubmit={handleSubmit} noValidate>
      <input value={email}
             onChange={(e) => setEmail(e.target.value)}
             aria-invalid={!!error}
             aria-describedby="email-error" />
      {error && <p id="email-error" role="alert">{error}</p>}
      <button disabled={!!error}>Sign up</button>
    </form>
  );
}
```
- `noValidate` disables native bubbles so you control messaging.
- `aria-invalid` + `aria-describedby` link errors to inputs for screen readers.

### Native constraint validation
```jsx
<input required minLength={3} pattern="[A-Za-z]+" />
```
The browser blocks submission; combine with small JS checks for custom messages.

---

## File uploads (must be uncontrolled)
```jsx
function Upload() {
  const [file, setFile] = useState(null);

  function handleSubmit(e) {
    e.preventDefault();
    const data = new FormData();
    data.append('file', file);
    fetch('/api/upload', { method: 'POST', body: data });
  }

  return (
    <form onSubmit={handleSubmit}>
      <input type="file" onChange={(e) => setFile(e.target.files[0])} />
      <button disabled={!file}>Upload</button>
    </form>
  );
}
```
Do **not** set `value` on a file input. Use `FormData`; let the browser set the
`Content-Type` boundary (don't set it manually).

---

## Form libraries
For complex forms (dynamic fields, cross-field validation, performance), use a
library:
- **React Hook Form** — uncontrolled-first, minimal re-renders, tiny.
- **Formik** — controlled, batteries-included.

React Hook Form example:
```jsx
import { useForm } from 'react-hook-form';

function Profile() {
  const { register, handleSubmit, formState: { errors } } =
    useForm({ defaultValues: { name: '' } });

  return (
    <form onSubmit={handleSubmit((data) => console.log(data))}>
      <input {...register('name', { required: 'Name is required' })} />
      {errors.name && <p role="alert">{errors.name.message}</p>}
      <button>Save</button>
    </form>
  );
}
```

---

## Common pitfalls & patterns
- Forgetting `e.preventDefault()` → full page reload.
- Mutating state directly instead of returning a new object.
- Setting `value` without `onChange` (read-only input warning).
- Using array index as `key` for reorderable inputs (state misassociation).
- Giving `<label>` a `for` instead of React's `htmlFor` (or wrapping the input).
- Storing derived validation state redundantly — compute it.

## Revision Points
1. Controlled = state drives input; uncontrolled = DOM drives, read via ref.
2. Always `e.preventDefault()` in `onSubmit`.
3. Handle many fields via `name` + a single state updater.
4. File inputs are uncontrolled; use `FormData`.
5. Validate on the client for UX **and** the server for safety.
6. Use `aria-invalid`/`aria-describedby` for accessible error messaging.

## Practice Exercises

1. **Basic — Controlled login form.** Build a login form with controlled `email` and `password` inputs. On submit, prevent default and display the submitted values below the form.
   Expected: Inputs reflect state as the user types; submitting shows the entered values and does not reload the page.

2. **Intermediate — Signup validation.** Add client-side validation: required name, valid email, password min length 8. Show per-field error messages and disable submit when invalid. Use `aria-invalid` and `aria-describedby`.
   Expected: Invalid fields show messages; valid submission clears errors; screen readers can associate errors with inputs.

3. **Challenge — Dynamic order form.** Build a form with a list of line items (product + qty) where users can add/remove rows. Validate that at least one row exists and all quantities are > 0, then submit as JSON.
   Expected: Rows can be added/removed without losing other row values; invalid quantities block submit; payload contains all rows.
