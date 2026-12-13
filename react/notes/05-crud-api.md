# 05 - CRUD with APIs (Fetch, Axios, Loading & Errors)

## Overview
Most React apps consume REST APIs. A typical CRUD screen reads, creates, updates,
and deletes resources, handling loading and error states. A small API service
module keeps components clean.

## Diagram — Data flow in a CRUD screen
```mermaid
flowchart LR
    Mount["Component mounts"] --> Fetch["GET /api/products"]
    Fetch -->|success| State["setProducts(data)"]
    Fetch -->|error| Err["setError"]
    Form["Form submit"] --> Post["POST /api/products"]
    Post --> Refetch["Refetch or optimistic update"]
```

## API service module
```js
// services/api.js
const BASE = import.meta.env.VITE_API_URL ?? '/api';

async function request(path, options = {}) {
    const res = await fetch(`${BASE}${path}`, {
        headers: { 'Content-Type': 'application/json', ...options.headers },
        ...options,
    });
    if (!res.ok) {
        const body = await res.json().catch(() => ({}));
        throw new Error(body.message || `HTTP ${res.status}`);
    }
    return res.status === 204 ? null : res.json();
}

export const productApi = {
    list: () => request('/products'),
    get: (id) => request(`/products/${id}`),
    create: (data) => request('/products', {
        method: 'POST', body: JSON.stringify(data),
    }),
    update: (id, data) => request(`/products/${id}`, {
        method: 'PUT', body: JSON.stringify(data),
    }),
    remove: (id) => request(`/products/${id}`, { method: 'DELETE' }),
};
```

## Listing with loading & error
```jsx
function ProductList() {
    const [products, setProducts] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        let cancelled = false;
        productApi.list()
            .then(data => { if (!cancelled) setProducts(data); })
            .catch(err => { if (!cancelled) setError(err.message); })
            .finally(() => { if (!cancelled) setLoading(false); });
        return () => { cancelled = true; };
    }, []);

    if (loading) return <p>Loading…</p>;
    if (error) return <p role="alert">Error: {error}</p>;

    return (
        <ul>
            {products.map(p => (
                <li key={p.id}>{p.name} — ${p.price}</li>
            ))}
        </ul>
    );
}
```

## Create form
```jsx
function ProductForm({ onCreated }) {
    const [form, setForm] = useState({ name: '', price: '' });
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState(null);

    const change = e =>
        setForm(prev => ({ ...prev, [e.target.name]: e.target.value }));

    const submit = async (e) => {
        e.preventDefault();
        setSaving(true);
        setError(null);
        try {
            const created = await productApi.create({
                name: form.name,
                price: Number(form.price),
            });
            onCreated(created);
        } catch (err) {
            setError(err.message);
        } finally {
            setSaving(false);
        }
    };

    return (
        <form onSubmit={submit}>
            <input name="name" value={form.name} onChange={change} required />
            <input name="price" type="number" value={form.price}
                   onChange={change} required />
            <button disabled={saving}>{saving ? 'Saving…' : 'Save'}</button>
            {error && <p role="alert">{error}</p>}
        </form>
    );
}
```

## Update & delete
```jsx
const update = async (id, data) => {
    const updated = await productApi.update(id, data);
    setProducts(prev => prev.map(p => p.id === id ? updated : p));
};

const remove = async (id) => {
    if (!confirm('Delete this product?')) return;
    await productApi.remove(id);
    setProducts(prev => prev.filter(p => p.id !== id));
};
```

## Optimistic vs pessimistic updates
```mermaid
flowchart TD
    subgraph Pessimistic
        A1[Send request] --> A2[Wait] --> A3[Update UI]
    end
    subgraph Optimistic
        B1[Update UI immediately] --> B2[Send request]
        B2 -->|success| B3[Keep]
        B2 -->|failure| B4[Rollback + error]
    end
```

## Using Axios (alternative)
```js
import axios from 'axios';

const api = axios.create({ baseURL: '/api' });

api.interceptors.request.use(cfg => {
    const token = localStorage.getItem('token');
    if (token) cfg.headers.Authorization = `Bearer ${token}`;
    return cfg;
});

api.interceptors.response.use(
    res => res,
    err => Promise.reject(err.response?.data ?? err)
);
```
Axios auto-parses JSON and rejects on non-2xx, unlike `fetch`.

## Auth header pattern
```js
fetch('/api/orders', {
    headers: { Authorization: `Bearer ${token}` }
});
```

## Common Pitfalls
- Not handling loading/empty/error states.
- Letting `fetch` 4xx/5xx pass silently (check `res.ok`).
- Mutating state instead of creating new arrays.
- Race conditions when params change quickly (use AbortController or a flag).
- Storing JWTs in `localStorage` without XSS awareness.

## Revision Points
1. Centralize API calls in a service module.
2. Always model loading, error, and empty states.
3. `fetch` needs `res.ok`; Axios throws on non-2xx.
4. Update state immutably after mutations.
5. Handle request cancellation and races.

## Practice Exercises

1. **Basic — Product list fetch.** Build a `ProductList` that fetches `/api/products` on mount, storing `products`, `loading`, and `error` state. Render "Loading…", an error message, or the product list.
   Expected: The list renders on success; a failed request shows the error; loading appears only during the request.

2. **Intermediate — Create and delete.** Add a `ProductForm` that POSTs a new product via the `productApi.create` service and calls `onCreated` to append it immutably. Add a Delete button per row that confirms, calls the API, then filters state.
   Expected: Saving adds the new item without a page reload; deleting removes only the selected item; buttons disable while saving.

3. **Challenge — Edit with race safety.** Implement inline editing: clicking "Edit" loads a product into a form, submitting calls `PUT /api/products/:id` and replaces the item in state. Use an `AbortController` or cancelled flag so only the latest fetch applies when switching products quickly.
   Expected: Updating replaces the correct row; stale responses do not overwrite newer data; errors surface without losing the existing list.
