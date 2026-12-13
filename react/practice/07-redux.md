# 07 - Redux & Redux Toolkit — Practice

Source: [07 - Redux & Redux Toolkit](../notes/07-redux.md)

## Practice Exercises

1. **Basic — Counter slice.** Create a `counterSlice` with `inc`, `dec`, and `reset` reducers, configure the store, and build a `Counter` component using `useSelector` and `useDispatch`.
   Expected: Buttons dispatch actions and the count updates; reset returns to the initial state; Redux DevTools shows each action.

2. **Intermediate — Cart slice with selectors.** Implement a `cartSlice` with `addItem` and `removeItem`. Add a `selectCartTotal` selector that sums `price * qty`. Render a cart badge showing item count and total.
   Expected: Adding/removing items updates count and total correctly; selectors compute derived data (no total stored in state).

3. **Challenge — Async products thunk.** Build a `productsSlice` using `createAsyncThunk` to fetch `/api/products`. Handle `pending/fulfilled/rejected` in `extraReducers` and dispatch the thunk from a `ProductPage` on mount when status is `idle`.
   Expected: UI shows loading then products; a failed request shows the error; retry dispatches the thunk again and transitions states correctly.
