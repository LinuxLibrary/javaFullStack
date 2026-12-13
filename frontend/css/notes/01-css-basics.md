# CSS Basics

## Overview
CSS (Cascading Style Sheets) describes how HTML elements should be displayed. It controls layout, colors, typography, spacing, and responsive behavior.

## Ways to Add CSS
- **Inline**: `style="..."` on an element (highest priority, hard to maintain).
- **Internal**: `<style>` block inside `<head>` (useful for a single page).
- **External**: Separate `.css` file linked with `<link rel="stylesheet" href="...">` (best for reuse across pages).

## Selectors
CSS selectors target elements to apply styles.
- Element selector: `div`, `p`
- Class selector: `.card`
- ID selector: `#main`
- Child selector: `ul > li`

## Specificity and Cascade
- Styles are applied based on specificity (ID > class > element).
- Later rules override earlier ones if they have equal specificity.

## Common Pitfalls
- Inline styles override external styles, making them hard to override.
- Overusing `!important` makes stylesheet behavior unpredictable.
- Forgetting that `id` selectors are more specific than class selectors.

## Example snippet
```css
.button {
  background-color: green;
  color: white;
  padding: 10px;
}
```

## Example files
- [code/01inline.html](../code/01inline.html) (inline styles)
- [code/02internal.html](../code/02internal.html) (internal `<style>` block)
- [code/03external.html](../code/03external.html) (external stylesheet)
- [code/style.css](../code/style.css) (example stylesheet)

## Practice Exercises

1. **Basic — Style a button.** In an external stylesheet set `.button { background-color: green; color: white; padding: 10px; }` and link it from the page. Expected: a green button with white text and 10px padding.
2. **Intermediate — Win the cascade.** Give `.card` one color and `#main .card` another, predict the winner, then remove the ID selector. Expected: the ID rule wins; removing it reveals the class color.
3. **Challenge — Three ways to add CSS.** Style the same `<h1>` with inline, internal, and external rules. Note which wins, then refactor to a single class. Expected: inline wins before the refactor; consistent styling after.
