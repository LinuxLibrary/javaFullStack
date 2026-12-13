# 01 - Bootstrap Framework

## Overview
Bootstrap is a CSS framework providing a responsive grid, prebuilt components
(buttons, cards, modals, navbars), and utility classes. It accelerates UI
development with consistent styling and mobile-first defaults.

## Why it matters
- Quickly build responsive layouts without custom CSS.
- Accessible, tested components.
- Widely used and easy to integrate with any backend (including Spring Boot).

## Setup (CDN)
```html
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
      rel="stylesheet">
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
```

## Diagram — Grid system
```mermaid
flowchart TD
    Container --> Row
    Row --> Col1["col-12 col-md-6"]
    Row --> Col2["col-12 col-md-6"]
    Col1 --> Content1
    Col2 --> Content2
```
- 12-column grid.
- Breakpoints: `sm` (576), `md` (768), `lg` (992), `xl` (1200), `xxl` (1400).

## Grid examples
```html
<div class="container">
    <div class="row g-3">
        <div class="col-12 col-md-6 col-lg-4">Card 1</div>
        <div class="col-12 col-md-6 col-lg-4">Card 2</div>
        <div class="col-12 col-md-6 col-lg-4">Card 3</div>
    </div>
</div>
```
- `col-12` = full width on mobile.
- `col-md-6` = half width from `md` up.
- `g-3` = gutter spacing.

## Containers
| Class | Behavior |
|-------|----------|
| `.container` | Fixed max-width per breakpoint |
| `.container-fluid` | Full width |
| `.container-md` | Fluid below `md`, fixed above |

## Buttons
```html
<button class="btn btn-primary">Primary</button>
<button class="btn btn-outline-secondary">Outline</button>
<button class="btn btn-danger btn-sm">Small</button>
```
Variants: `primary`, `secondary`, `success`, `danger`, `warning`, `info`,
`light`, `dark`, plus `btn-outline-*`.

## Cards
```html
<div class="card" style="width: 18rem;">
    <img src="pen.png" class="card-img-top" alt="Pen">
    <div class="card-body">
        <h5 class="card-title">Pen</h5>
        <p class="card-text">A smooth blue pen.</p>
        <a href="#" class="btn btn-primary">Buy</a>
    </div>
</div>
```

## Navbar (responsive)
```html
<nav class="navbar navbar-expand-lg bg-body-tertiary">
    <div class="container">
        <a class="navbar-brand" href="/">Shop</a>
        <button class="navbar-toggler" type="button"
                data-bs-toggle="collapse" data-bs-target="#nav">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="nav">
            <ul class="navbar-nav ms-auto">
                <li class="nav-item"><a class="nav-link" href="#">Home</a></li>
                <li class="nav-item"><a class="nav-link" href="#">Products</a></li>
            </ul>
        </div>
    </div>
</nav>
```

## Forms
```html
<form>
    <div class="mb-3">
        <label for="email" class="form-label">Email</label>
        <input type="email" class="form-control" id="email" required>
        <div class="form-text">We never share your email.</div>
    </div>
    <div class="form-check">
        <input class="form-check-input" type="checkbox" id="terms">
        <label class="form-check-label" for="terms">Accept terms</label>
    </div>
    <button class="btn btn-success">Submit</button>
</form>
```

## Components
| Component | Classes |
|-----------|---------|
| Alert | `.alert .alert-warning` |
| Badge | `.badge .bg-primary` |
| Modal | `.modal`, `data-bs-toggle="modal"` |
| Accordion | `.accordion` |
| Carousel | `.carousel` |
| Toast | `.toast` |
| Dropdown | `.dropdown` |
| Pagination | `.pagination` |
| Table | `.table .table-striped` |

### Modal (trigger + markup)
```html
<button class="btn btn-primary"
        data-bs-toggle="modal" data-bs-target="#myModal">
    Open
</button>

<div class="modal fade" id="myModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title">Title</h5>
                <button class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">Content…</div>
            <div class="modal-footer">
                <button class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
            </div>
        </div>
    </div>
</div>
```

## Utilities (spacing, display, flex)
```html
<div class="d-flex justify-content-between align-items-center gap-2">
    <span class="p-2">Left</span>
    <span class="m-0 text-muted">Right</span>
</div>

<div class="text-center bg-light rounded shadow p-4">
    Centered card
</div>
```
- Spacing: `m-*` (margin), `p-*` (padding), `0`–`5`, `auto`.
- Display: `d-none`, `d-block`, `d-flex`, `d-md-none`.
- Flex: `justify-content-*`, `align-items-*`, `flex-column`.
- Text: `text-center`, `text-muted`, `fw-bold`.
- Colors: `bg-primary`, `text-danger`.

## Helpers
```html
<div class="ratio ratio-16x9"><iframe src="..."></iframe></div>
<img src="x.jpg" class="img-fluid rounded" alt="">
<div class="visually-hidden">Screen-reader only</div>
```

## Customizing Bootstrap
- Override CSS variables:
```css
:root {
    --bs-primary: #6d28d9;
    --bs-border-radius: 0.5rem;
}
```
- Compile custom SCSS for deeper changes.

## Common Pitfalls
- Forgetting the JS bundle → modals/dropdowns don't work.
- Nesting containers incorrectly (containers should not nest).
- Mixing Bootstrap 4 and 5 classes.
- Overriding with `!important` instead of variables.
- Ignoring accessibility (always add labels/alt).

## Revision Points
1. 12-column responsive grid with breakpoints.
2. Use containers → rows → columns.
3. Prebuilt components + utility classes speed development.
4. Customize via CSS variables/SCSS.
5. Include the JS bundle for interactive components.

## Practice Exercises

1. **Basic — Build a responsive 3-card row.** Save as `index.html` (with Bootstrap CDN):
   ```html
   <div class="container mt-4">
     <div class="row g-3">
       <div class="col-12 col-md-4"><div class="card p-3">Card 1</div></div>
       <div class="col-12 col-md-4"><div class="card p-3">Card 2</div></div>
       <div class="col-12 col-md-4"><div class="card p-3">Card 3</div></div>
     </div>
   </div>
   ```
   Expected: cards stack vertically on small screens and sit in one 3-column row at `md` and above.

2. **Intermediate — Add a collapsible navbar.** 
   ```html
   <nav class="navbar navbar-expand-lg bg-body-tertiary">
     <div class="container">
       <a class="navbar-brand" href="#">Shop</a>
       <button class="navbar-toggler" data-bs-toggle="collapse" data-bs-target="#nav">
         <span class="navbar-toggler-icon"></span>
       </button>
       <div class="collapse navbar-collapse" id="nav">
         <ul class="navbar-nav ms-auto"><li class="nav-item"><a class="nav-link" href="#">Home</a></li></ul>
       </div>
     </div>
   </nav>
   ```
   Expected: hamburger toggles the menu on small screens; links show inline on `lg+` (requires JS bundle).

3. **Challenge — Build a modal-backed confirm action.** 
   ```html
   <button class="btn btn-danger" data-bs-toggle="modal" data-bs-target="#confirm">Delete</button>
   <div class="modal fade" id="confirm" tabindex="-1"><div class="modal-dialog"><div class="modal-content">
     <div class="modal-header"><h5 class="modal-title">Confirm</h5></div>
     <div class="modal-body">Delete this item?</div>
     <div class="modal-footer"><button class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
     <button class="btn btn-danger">Delete</button></div>
   </div></div></div>
   ```
   Expected: clicking "Delete" opens a centered dialog; "Cancel"/close dismisses it without page reload.
