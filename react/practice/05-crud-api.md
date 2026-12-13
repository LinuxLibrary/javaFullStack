# 05 - CRUD with APIs (Fetch, Axios, Loading & Errors) — Practice

Source: [05 - CRUD with APIs (Fetch, Axios, Loading & Errors)](../notes/05-crud-api.md)

## Practice Exercises

1. **Basic — Product list fetch.** Build a `ProductList` that fetches `/api/products` on mount, storing `products`, `loading`, and `error` state. Render "Loading…", an error message, or the product list.
   Expected: The list renders on success; a failed request shows the error; loading appears only during the request.

2. **Intermediate — Create and delete.** Add a `ProductForm` that POSTs a new product via the `productApi.create` service and calls `onCreated` to append it immutably. Add a Delete button per row that confirms, calls the API, then filters state.
   Expected: Saving adds the new item without a page reload; deleting removes only the selected item; buttons disable while saving.

3. **Challenge — Edit with race safety.** Implement inline editing: clicking "Edit" loads a product into a form, submitting calls `PUT /api/products/:id` and replaces the item in state. Use an `AbortController` or cancelled flag so only the latest fetch applies when switching products quickly.
   Expected: Updating replaces the correct row; stale responses do not overwrite newer data; errors surface without losing the existing list.
