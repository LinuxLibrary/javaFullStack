# 01 - React Introduction, JSX & Setup — Practice

Source: [01 - React Introduction, JSX & Setup](../notes/01-react-intro-jsx.md)

## Practice Exercises

1. **Basic — Product card with props.** Create a `ProductCard` component that receives a `product` prop (`{ id, name, price, inStock }`) and renders the name, price, and either "In stock" or "Out of stock" using conditional rendering. Render a list of 3 products in `App`.
   Expected: Three cards display; out-of-stock items show "Out of stock" and each list item uses a stable `key={product.id}`.

2. **Intermediate — Composable layout.** Build a `Panel` component that uses `children` and a `title` prop, then compose it to show a "Featured" panel containing a mapped list of product names. Extract a `Badge` component for the price.
   Expected: The panel renders its title and children; changing the products array updates the list without console key warnings.

3. **Challenge — Mini catalog view.** Build a small catalog: an `App` holding a `products` array, a `ProductList` that maps to `ProductCard`, and conditional UI showing "No products yet" when the array is empty. Add a button that toggles a `showPrices` prop to hide/show prices.
   Expected: Toggling hides/shows prices across all cards; empty state renders correctly when the list is cleared.
