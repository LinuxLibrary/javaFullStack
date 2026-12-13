# 04 - React Router (Routing, Nested & Dynamic Routes)

## Overview
React Router enables client-side routing in a single-page app (SPA): it maps
URLs to components without full page reloads. It supports nested routes,
dynamic params, protected routes, and navigation hooks.

## Why it matters
- SPAs need multiple "pages" (home, products, detail, login).
- URL state (shareable/bookmarkable) improves UX.
- Nested layouts and protected routes are common requirements.

## Diagram — Routing flow
```mermaid
flowchart LR
    URL["URL /products/42"] --> Router["BrowserRouter"]
    Router --> Routes --> Route["Route path=/products/:id"]
    Route --> Comp["<ProductDetail />"]
    Comp --> UI[Rendered page]
```

## Setup
```bash
npm install react-router-dom
```
```jsx
import { BrowserRouter, Routes, Route } from 'react-router-dom';

function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/" element={<Home />} />
                <Route path="/products" element={<Products />} />
                <Route path="/products/:id" element={<ProductDetail />} />
                <Route path="*" element={<NotFound />} />
            </Routes>
        </BrowserRouter>
    );
}
```

## Dynamic routes
```jsx
import { useParams } from 'react-router-dom';

function ProductDetail() {
    const { id } = useParams();
    const [product, setProduct] = useState(null);

    useEffect(() => {
        fetch(`/api/products/${id}`)
            .then(r => r.json())
            .then(setProduct);
    }, [id]);

    if (!product) return <p>Loading…</p>;
    return <h1>{product.name}</h1>;
}
```

## Programmatic navigation
```jsx
import { useNavigate } from 'react-router-dom';

function Login() {
    const navigate = useNavigate();

    const submit = async (e) => {
        e.preventDefault();
        await login();
        navigate('/dashboard', { replace: true });
    };

    return <form onSubmit={submit}>…</form>;
}
```

## Links
```jsx
import { Link, NavLink } from 'react-router-dom';

<Link to="/products">Products</Link>

<NavLink
    to="/products"
    className={({ isActive }) => isActive ? 'active' : ''}>
    Products
</NavLink>
```
Use `Link`/`NavLink` instead of `<a href>` to avoid full reloads. Reserve `<a>`
for external links.

## Nested routes & layouts
```jsx
<Route path="/dashboard" element={<DashboardLayout />}>
    <Route index element={<Overview />} />
    <Route path="orders" element={<Orders />} />
    <Route path="settings" element={<Settings />} />
</Route>
```
```jsx
import { Outlet } from 'react-router-dom';

function DashboardLayout() {
    return (
        <div className="dashboard">
            <Sidebar />
            <main><Outlet /></main>
        </div>
    );
}
```
```mermaid
flowchart TD
    Dashboard["/dashboard (layout)"] --> Index["index → Overview"]
    Dashboard --> Orders["/orders → Orders"]
    Dashboard --> Settings["/settings → Settings"]
```

## Protected routes
```jsx
function RequireAuth({ children }) {
    const { user } = useAuth();
    const location = useLocation();

    if (!user) {
        return <Navigate to="/login" state={{ from: location }} replace />;
    }
    return children;
}

<Route
    path="/dashboard"
    element={<RequireAuth><DashboardLayout /></RequireAuth>}
/>
```
After login, redirect back:
```jsx
const location = useLocation();
const from = location.state?.from?.pathname || '/dashboard';
navigate(from, { replace: true });
```

## Query parameters
```jsx
import { useSearchParams } from 'react-router-dom';

const [params, setParams] = useSearchParams();
const page = Number(params.get('page') || 1);

<button onClick={() => setParams({ page: page + 1 })}>Next</button>
```

## Route patterns
| Pattern | Example |
|---------|---------|
| Static | `/products` |
| Dynamic | `/products/:id` |
| Optional | `/products/:id?` |
| Wildcard | `*` |
| Nested | `/dashboard/orders` |

## Common Pitfalls
- Using `<a>` for internal links (full reload).
- Forgetting `<Outlet />` in layout routes.
- Reading params before the data loads (guard with loading state).
- Not handling unknown URLs (`*` route).
- Protecting only the UI, not the backend API.

## Revision Points
1. `BrowserRouter` + `Routes` + `Route` map URLs to components.
2. `useParams` reads dynamic segments.
3. `useNavigate` for programmatic navigation.
4. Nested routes + `<Outlet />` for layouts.
5. Protect routes client-side **and** server-side.

## Practice Exercises

1. **Basic — Two-page app.** Set up `BrowserRouter` with routes for `/` (`Home`) and `/about` (`About`) and a `Navbar` using `NavLink` that highlights the active route. Add a `*` route rendering "Not Found".
   Expected: Clicking links swaps pages without a full reload; the active link gets the active class; unknown URLs show "Not Found".

2. **Intermediate — Dynamic product detail.** Add a `/products/:id` route. In `ProductDetail`, read `id` with `useParams`, fetch the product on mount/id change, and render loading/error states. Add a "Back" button using `useNavigate()`.
   Expected: Visiting `/products/42` loads product 42; changing the URL param refetches; "Back" navigates to the previous page.

3. **Challenge — Protected dashboard layout.** Create nested routes under `/dashboard` with a layout using `<Outlet />` and child routes `index`, `orders`, and `settings`. Wrap with a `RequireAuth` component that redirects unauthenticated users to `/login` and preserves the original location.
   Expected: Unauthed users hitting `/dashboard/orders` land on `/login`; after login they return to `/dashboard/orders`; nested pages render inside the layout.
