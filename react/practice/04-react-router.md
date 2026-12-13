# 04 - React Router (Routing, Nested & Dynamic Routes) — Practice

Source: [04 - React Router (Routing, Nested & Dynamic Routes)](../notes/04-react-router.md)

## Practice Exercises

1. **Basic — Two-page app.** Set up `BrowserRouter` with routes for `/` (`Home`) and `/about` (`About`) and a `Navbar` using `NavLink` that highlights the active route. Add a `*` route rendering "Not Found".
   Expected: Clicking links swaps pages without a full reload; the active link gets the active class; unknown URLs show "Not Found".

2. **Intermediate — Dynamic product detail.** Add a `/products/:id` route. In `ProductDetail`, read `id` with `useParams`, fetch the product on mount/id change, and render loading/error states. Add a "Back" button using `useNavigate()`.
   Expected: Visiting `/products/42` loads product 42; changing the URL param refetches; "Back" navigates to the previous page.

3. **Challenge — Protected dashboard layout.** Create nested routes under `/dashboard` with a layout using `<Outlet />` and child routes `index`, `orders`, and `settings`. Wrap with a `RequireAuth` component that redirects unauthenticated users to `/login` and preserves the original location.
   Expected: Unauthed users hitting `/dashboard/orders` land on `/login`; after login they return to `/dashboard/orders`; nested pages render inside the layout.
