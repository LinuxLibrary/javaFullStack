# 01 - React Introduction, JSX & Setup

## Overview
React is a JavaScript library for building user interfaces from reusable
**components**. It uses a **declarative** model: you describe what the UI should
look like for a given state, and React updates the DOM efficiently via a
**virtual DOM** and reconciliation.

## Why it matters
- Component-based UIs scale across large apps.
- Declarative rendering reduces manual DOM bugs.
- Huge ecosystem and job demand.

## Diagram — React rendering
```mermaid
flowchart LR
    State["State / props"] --> Render["render() → React elements"]
    Render --> VD["Virtual DOM"]
    VD --> Diff["Reconciliation (diff)"]
    Diff --> Patch["Minimal real DOM updates"]
```

## Project setup (Vite)
```bash
npm create vite@latest shop-ui -- --template react
cd shop-ui
npm install
npm run dev
```

## Project structure
```
src/
├── main.jsx
├── App.jsx
├── components/
│   ├── Navbar.jsx
│   └── ProductCard.jsx
├── pages/
│   ├── Home.jsx
│   └── Products.jsx
└── services/
    └── api.js
```

## Entry point
```jsx
// main.jsx
import React from 'react';
import ReactDOM from 'react-dom/client';
import App from './App';
import './index.css';

ReactDOM.createRoot(document.getElementById('root')).render(
    <React.StrictMode>
        <App />
    </React.StrictMode>
);
```

## JSX
JSX is HTML-like syntax that compiles to `React.createElement` calls.
```jsx
function App() {
    const name = 'Arjun';
    return (
        <div className="app">
            <h1>Hello {name}</h1>
            <p>2 + 2 = {2 + 2}</p>
        </div>
    );
}
```

### JSX rules
- Return a **single root** element (or a Fragment `<>...</>`).
- Use `className` instead of `class`.
- Close all tags (`<img />`).
- Expressions in `{ }`.
- `htmlFor` instead of `for`.
- Style is an object: `style={{ color: 'red' }}`.

```jsx
function List({ items }) {
    return (
        <ul>
            {items.map(item => (
                <li key={item.id}>{item.name}</li>
            ))}
        </ul>
    );
}
```

## Components
```jsx
// Function component (preferred)
function Greeting({ name }) {
    return <h1>Hello, {name}!</h1>;
}

export default Greeting;
```

## Props (read-only data)
```jsx
function ProductCard({ product }) {
    return (
        <div className="card">
            <h3>{product.name}</h3>
            <p>${product.price}</p>
        </div>
    );
}

<ProductCard product={{ id: 1, name: 'Pen', price: 2 }} />
```

### Props with defaults
```jsx
function Button({ label = 'Submit', onClick }) {
    return <button onClick={onClick}>{label}</button>;
}
```

### PropTypes (runtime check) or TypeScript
```jsx
import PropTypes from 'prop-types';

ProductCard.propTypes = {
    product: PropTypes.shape({
        id: PropTypes.number.isRequired,
        name: PropTypes.string.isRequired,
        price: PropTypes.number.isRequired,
    }).isRequired,
};
```

## Composition
```jsx
function Card({ children }) {
    return <div className="card">{children}</div>;
}

<Card>
    <h3>Title</h3>
    <p>Body</p>
</Card>
```

## Conditional rendering
```jsx
{isLoggedIn && <Dashboard />}
{isLoading ? <Spinner /> : <List items={items} />}
{role === 'ADMIN' && <AdminPanel />}
```

## Lists & keys
```jsx
{products.map(p => (
    <ProductCard key={p.id} product={p} />
))}
```
- `key` must be stable and unique (use IDs, not array index).
- Keys help React reconcile efficiently.

## Component tree
```mermaid
flowchart TD
    App --> Navbar
    App --> Home
    Home --> ProductList
    ProductList --> ProductCard
    ProductCard --> Button
```

## Common Pitfalls
- Using array index as `key` when list order changes.
- Mutating props inside a component.
- Returning multiple siblings without a fragment.
- Using `class` instead of `className`.
- Forgetting to import components.

## Revision Points
1. React = components + declarative rendering + virtual DOM.
2. JSX compiles to `React.createElement`.
3. Props are read-only inputs.
4. Return one root element (use fragments).
5. Use stable `key`s for lists.

## Practice Exercises

1. **Basic — Product card with props.** Create a `ProductCard` component that receives a `product` prop (`{ id, name, price, inStock }`) and renders the name, price, and either "In stock" or "Out of stock" using conditional rendering. Render a list of 3 products in `App`.
   Expected: Three cards display; out-of-stock items show "Out of stock" and each list item uses a stable `key={product.id}`.

2. **Intermediate — Composable layout.** Build a `Panel` component that uses `children` and a `title` prop, then compose it to show a "Featured" panel containing a mapped list of product names. Extract a `Badge` component for the price.
   Expected: The panel renders its title and children; changing the products array updates the list without console key warnings.

3. **Challenge — Mini catalog view.** Build a small catalog: an `App` holding a `products` array, a `ProductList` that maps to `ProductCard`, and conditional UI showing "No products yet" when the array is empty. Add a button that toggles a `showPrices` prop to hide/show prices.
   Expected: Toggling hides/shows prices across all cards; empty state renders correctly when the list is cleared.
