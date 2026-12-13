# 07 - Redux & Redux Toolkit

## Overview
Redux is a predictable state container. State lives in a single **store**,
changes only via **actions** processed by pure **reducers**, and components read
state via **selectors** or hooks. **Redux Toolkit (RTK)** is the modern, concise
way to write Redux.

## Why it matters
- Complex apps need centralized, debuggable state.
- Redux DevTools enable time-travel debugging.
- RTK reduces boilerplate and encourages best practices.

## Diagram — Redux data flow
```mermaid
flowchart LR
    UI["Component"] -->|dispatch(action)| Store
    Store -->|reducer(state, action)| Store
    Store -->|new state| UI
    UI -->|useSelector| Store
```

## When to use Redux
- State shared across many distant components.
- Frequent complex updates.
- Need for middleware, DevTools, or undo/redo.
- Not for local component state or simple forms.

## Install
```bash
npm install @reduxjs/toolkit react-redux
```

## Store setup
```js
// app/store.js
import { configureStore } from '@reduxjs/toolkit';
import productsReducer from '../features/products/productsSlice';
import cartReducer from '../features/cart/cartSlice';

export const store = configureStore({
    reducer: {
        products: productsReducer,
        cart: cartReducer,
    },
});
```

## Provide the store
```jsx
// main.jsx
import { Provider } from 'react-redux';
import { store } from './app/store';

<Provider store={store}>
    <App />
</Provider>
```

## Slice (state + reducers + actions)
```js
// features/cart/cartSlice.js
import { createSlice } from '@reduxjs/toolkit';

const cartSlice = createSlice({
    name: 'cart',
    initialState: { items: [] },
    reducers: {
        addItem(state, action) {
            state.items.push(action.payload);   // Immer handles immutability
        },
        removeItem(state, action) {
            state.items = state.items.filter(i => i.id !== action.payload);
        },
        clear(state) {
            state.items = [];
        },
    },
});

export const { addItem, removeItem, clear } = cartSlice.actions;
export const selectCartItems = state => state.cart.items;
export const selectCartCount = state =>
    state.cart.items.reduce((n, i) => n + i.qty, 0);

export default cartSlice.reducer;
```

## Using in components
```jsx
import { useSelector, useDispatch } from 'react-redux';
import { addItem, selectCartCount } from './features/cart/cartSlice';

function CartBadge({ product }) {
    const count = useSelector(selectCartCount);
    const dispatch = useDispatch();

    return (
        <>
            <span>Cart: {count}</span>
            <button onClick={() => dispatch(addItem(product))}>Add</button>
        </>
    );
}
```

## Async with `createAsyncThunk`
```js
import { createAsyncThunk, createSlice } from '@reduxjs/toolkit';

export const fetchProducts = createAsyncThunk(
    'products/fetch',
    async (_, { rejectWithValue }) => {
        try {
            const res = await fetch('/api/products');
            if (!res.ok) throw new Error(`HTTP ${res.status}`);
            return await res.json();
        } catch (err) {
            return rejectWithValue(err.message);
        }
    }
);

const productsSlice = createSlice({
    name: 'products',
    initialState: { items: [], status: 'idle', error: null },
    reducers: {},
    extraReducers: builder => {
        builder
            .addCase(fetchProducts.pending, state => {
                state.status = 'loading';
            })
            .addCase(fetchProducts.fulfilled, (state, action) => {
                state.status = 'succeeded';
                state.items = action.payload;
            })
            .addCase(fetchProducts.rejected, (state, action) => {
                state.status = 'failed';
                state.error = action.payload;
            });
    },
});

export default productsSlice.reducer;
```
```jsx
useEffect(() => {
    if (status === 'idle') dispatch(fetchProducts());
}, [status, dispatch]);
```

## Thunk lifecycle
```mermaid
stateDiagram-v2
    [*] --> idle
    idle --> loading: pending
    loading --> succeeded: fulfilled
    loading --> failed: rejected
    failed --> loading: retry
```

## RTK Query (data fetching)
RTK Query generates hooks for server state with caching.
```js
import { createApi, fetchBaseQuery } from '@reduxjs/toolkit/query/react';

export const api = createApi({
    reducerPath: 'api',
    baseQuery: fetchBaseQuery({ baseUrl: '/api' }),
    endpoints: build => ({
        getProducts: build.query({
            query: () => 'products',
        }),
        addProduct: build.mutation({
            query: body => ({
                url: 'products',
                method: 'POST',
                body,
            }),
        }),
    }),
});

export const { useGetProductsQuery, useAddProductMutation } = api;
```
- Handles caching, loading, refetching, and invalidation automatically.
- Prefer it for server data; keep Redux slices for client state.

## Redux vs Context vs RTK Query
| Need | Tool |
|------|------|
| Local component state | `useState` |
| App-wide low-frequency state | Context |
| Complex client state | Redux/RTK slice |
| Server data caching | RTK Query / React Query |

## Common Pitfalls
- Mutating state outside reducers.
- Putting server cache and UI state in the same slice.
- Storing derived data instead of selecting it.
- Forgetting `Provider`.
- Overusing Redux for trivial state.

## Revision Points
1. Redux = store + actions + reducers + selectors.
2. RTK's `createSlice` generates actions/reducers.
3. Immer allows "mutating" syntax safely in reducers.
4. `createAsyncThunk` handles async flows.
5. RTK Query manages server-state caching.

## Practice Exercises

1. **Basic — Counter slice.** Create a `counterSlice` with `inc`, `dec`, and `reset` reducers, configure the store, and build a `Counter` component using `useSelector` and `useDispatch`.
   Expected: Buttons dispatch actions and the count updates; reset returns to the initial state; Redux DevTools shows each action.

2. **Intermediate — Cart slice with selectors.** Implement a `cartSlice` with `addItem` and `removeItem`. Add a `selectCartTotal` selector that sums `price * qty`. Render a cart badge showing item count and total.
   Expected: Adding/removing items updates count and total correctly; selectors compute derived data (no total stored in state).

3. **Challenge — Async products thunk.** Build a `productsSlice` using `createAsyncThunk` to fetch `/api/products`. Handle `pending/fulfilled/rejected` in `extraReducers` and dispatch the thunk from a `ProductPage` on mount when status is `idle`.
   Expected: UI shows loading then products; a failed request shows the error; retry dispatches the thunk again and transitions states correctly.
