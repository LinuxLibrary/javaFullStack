# 04 - Bootstrap Utilities & Customization

## Overview
Bootstrap's **utility classes** apply single-purpose styles (spacing, display,
flex, text, color, borders, sizing) directly in markup, eliminating lots of
custom CSS. When utilities aren't enough, Bootstrap is customized through **CSS
variables**, **SCSS** compilation, and the **theme API**. This note covers the
utility system and the main customization paths.

## Why it matters
- Utilities dramatically reduce custom CSS and naming bikeshedding.
- The spacing/display/flex utilities compose into complex layouts fast.
- Proper customization (variables/SCSS) avoids fighting the framework with
  `!important`.

---

## Spacing utilities
Pattern: `{property}{sides}-{size}` and responsive `{property}{sides}-{bp}-{size}`.

- properties: `m` (margin), `p` (padding)
- sides: `t` top, `b` bottom, `s` start (left in LTR), `e` end (right),
  `x` both inline, `y` both block, blank = all
- sizes: `0` (0), `1` (.25rem), `2` (.5rem), `3` (1rem), `4` (1.5rem),
  `5` (3rem), `auto` (margin only)

```html
<div class="mt-3 mb-4 px-2 ps-4 py-auto me-auto">…</div>
<div class="mt-md-5 p-lg-4">responsive spacing</div>
```

| Class | Effect |
|-------|--------|
| `m-0` | margin: 0 |
| `mt-auto` | push to bottom in flex column |
| `mx-auto` | center a fixed-width block |
| `p-3` | padding: 1rem |
| `gap-2` | (flex/grid gap) |
| `ms-auto` | margin-inline-start auto (right-align in navbar) |

---

## Display & visibility
```html
<div class="d-none d-md-block">Hidden on small, shown md+</div>
<div class="d-flex d-lg-none">Flex on small only</div>
<span class="d-inline-block">inline-block</span>
```
Values: `none block inline inline-block flex inline-flex grid inline-grid
table` + responsive variants (`d-{bp}-{value}`).

Visibility helpers:
| Class | Keeps space? |
|-------|--------------|
| `d-none` | no (removed) |
| `invisible` | yes (visibility: hidden) |
| `visually-hidden` | yes; screen-reader only |

---

## Flexbox helpers
Bootstrap exposes flex utilities directly — often enough to skip custom CSS:

```html
<div class="d-flex flex-column flex-md-row
            justify-content-between align-items-center flex-wrap gap-3">
  <div>Left</div><div>Right</div>
</div>
```
| Group | Classes |
|-------|---------|
| Direction | `flex-row`, `flex-column`, `flex-md-row`, `flex-*-reverse` |
| Wrap | `flex-wrap`, `flex-nowrap`, `flex-*-wrap` |
| Justify | `justify-content-start/end/center/between/around/evenly` |
| Align items | `align-items-start/end/center/baseline/stretch` |
| Self align | `align-self-*` |
| Grow/shrink | `flex-grow-1`, `flex-shrink-0`, `flex-fill` |
| Order | `order-0..5`, `order-md-1` |

```mermaid
flowchart LR
    D["d-flex"] --> Dir["flex-row / flex-column"]
    Dir --> Just["justify-content-* (main axis)"]
    Just --> Align["align-items-* (cross axis)"]
    Align --> Gap["gap-* / flex-grow-*"]
```

---

## Grid/flex gap utilities
```html
<div class="d-grid gap-2">…</div>          <!-- button stack -->
<div class="d-flex gap-2 gap-md-4">…</div>
```
`d-grid` = `display:grid`; pairs with `gap-*` for evenly spaced stacks.

---

## Text utilities
| Class | Effect |
|-------|--------|
| `text-start/center/end` | alignment |
| `text-wrap`, `text-nowrap`, `text-truncate` | wrapping / ellipsis |
| `text-lowercase/uppercase/capitalize` | case |
| `fs-1`..`fs-6` | font size |
| `fw-light/normal/bold` | weight |
| `fst-italic` | italic |
| `lh-1`, `lh-sm`, `lh-lg` | line-height |
| `text-muted`, `text-primary` | color |
| `text-decoration-none` | remove underline |

---

## Color & background
```html
<p class="text-primary bg-warning">…</p>
<div class="text-bg-success p-2">accessible contrast combo</div>
<div class="bg-body-tertiary">theme-aware background</div>
```
- Color utilities: `text-{color}`, `bg-{color}`, `border-{color}`.
- `text-bg-*` guarantees readable foreground + background pairs.
- Opacity: `text-primary-emphasis`, `bg-primary-subtle`, `opacity-50`.

---

## Sizing, borders, shadows, radius
```html
<div class="w-25 w-md-50 h-100">…</div>
<div class="border rounded-3 shadow-sm">…</div>
<img class="img-fluid rounded-circle" alt="">
```
- Sizing: `w-25/50/75/100/auto`, `h-100`, `mw-100`, `min-vh-100`, `vw-100`.
- Borders: `border`, `border-0/1..5`, `border-top`, `border-start`, `rounded-*`.
- Shadows: `shadow-sm`, `shadow`, `shadow-lg`, `shadow-none`.
- Position: `position-relative/absolute/fixed/sticky`, `top-0`, `z-3`.

### Special ratio/embed helpers
```html
<div class="ratio ratio-16x9"><iframe src="…"></iframe></div>
<img src="x.jpg" class="img-fluid" alt="">
```

---

## Customization path 1 — CSS variables (no build)
Bootstrap 5 exposes many values as CSS custom properties:
```css
:root {
  --bs-primary: #6d28d9;
  --bs-primary-rgb: 109, 40, 217;
  --bs-body-font-family: 'Inter', system-ui, sans-serif;
  --bs-border-radius: 0.5rem;
  --bs-body-bg: #0b0f19;
  --bs-body-color: #e5e7eb;
}
```
- The `-rgb` variant is required for utilities that build `rgba()` (e.g.
  `.bg-primary` opacity variants).
- Use `--bs-*` variables instead of overriding generated utility classes.

```mermaid
flowchart TD
    Vars["Override --bs-* variables"] --> Base["Changes cascade to components & utilities"]
    Base --> Simple["No build step needed"]
```

### Theme colors via data attributes
```html
<html data-bs-theme="dark"> … </html>
```
Bootstrap 5.3 supports `data-bs-theme="light|dark"` for automatic dark mode.

---

## Customization path 2 — SCSS (build required)
For deep changes (new colors, breakpoints, disabling features), compile
Bootstrap's SCSS with overrides **before** importing it:
```scss
// custom.scss
$primary: #6d28d9;
$enable-shadows: true;

@import "bootstrap/scss/functions";
@import "bootstrap/scss/variables";
@import "bootstrap/scss/variables-dark";
@import "bootstrap/scss/maps";
@import "bootstrap/scss/mixins";
@import "bootstrap/scss/utilities";

// Optional: extend the utility API
$utilities: map-merge(
  $utilities,
  ("opacity": map-merge(map-get($utilities, "opacity"),
    (responsive: true)))
);

@import "bootstrap/scss/bootstrap";
```
This regenerates CSS with your values and new utilities.

### Adding a custom color
```scss
$custom-colors: (
  "brand": #6d28d9,
);
$theme-colors: map-merge($theme-colors, $custom-colors);
```
Now `btn-brand`, `text-brand`, `bg-brand` all exist.

---

## Utility API (extend utilities)
```scss
$utilities: map-merge($utilities, (
  "opacity": (property: opacity, values: (0:0, 25:.25, 50:.5, 75:.75, 100:1))
));
```

---

## Performance & best practices
- Prefer utilities for one-off styling; use component classes for repeated
  structures.
- Don't mix a second framework's reset with Bootstrap's (conflicts).
- Keep custom CSS small; extend variables rather than override components.
- Import only the parts you need with SCSS to shrink the bundle.
- Purge unused CSS in production (bundlers handle partial).

## Common Pitfalls
- Overriding generated utilities with `!important` instead of variables.
- Forgetting `-rgb` variables so opacity utilities render wrong.
- Mixing Bootstrap 4 spacing (`ml-*`) with v5 logical (`ms-*`).
- Using `d-none` then trying to display with `d-block` later (order/specificity).
- Nesting `d-flex` without understanding it overrides `d-none` at breakpoints.
- Assuming CDN CSS can be tree-shaken (it can't — compile SCSS for that).

## Revision Points
1. Spacing = `{m|p}{side}-{size}` with responsive `{bp}` infix.
2. Display/flex utilities compose layouts without custom CSS.
3. `text-bg-*` gives accessible color pairs; `-rgb` vars power opacity.
4. Quick theme: override `--bs-*` CSS variables; deep theme: SCSS maps.
5. `data-bs-theme` toggles dark mode in v5.3+.
6. Extend colors via `$theme-colors` map-merge at build time.

## Practice Exercises

1. **Basic — Spacing and flex utilities.** 
   ```html
   <div class="d-flex justify-content-between align-items-center p-3 mt-4 border">
     <span class="fw-bold">Total</span>
     <span class="text-bg-primary px-2 rounded">$42</span>
   </div>
   ```
   Expected: a padded, bordered row with label left and a blue price pill right, vertically centered.

2. **Intermediate — Responsive show/hide.** 
   ```html
   <div class="d-none d-md-block alert alert-info">Desktop-only notice</div>
   <div class="d-block d-md-none alert alert-warning">Mobile-only notice</div>
   ```
   Expected: only the info alert shows at `md+`; only the warning alert shows below `md` (no overlap).

3. **Challenge — Theme customization with CSS variables.** 
   ```html
   <style>
     :root { --bs-primary: #6d28d9; --bs-primary-rgb: 109,40,217; --bs-border-radius: 0.75rem; }
   </style>
   <button class="btn btn-primary">Brand</button>
   <div class="bg-primary-subtle text-primary-emphasis p-3 rounded">Themed box</div>
   ```
   Expected: button and subtle box render in purple (not default blue) with rounded corners; no SCSS build required.
