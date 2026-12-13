# 03 - Bootstrap Components

## Overview
Bootstrap ships dozens of prebuilt, accessible components — buttons, cards,
navbars, modals, dropdowns, alerts, accordions, carousels, toasts, offcanvas,
tables, pagination, and more. Most are pure CSS; interactive ones (modal,
dropdown, collapse, toast, carousel, offcanvas, tooltip, popover) rely on the
**Bootstrap JS bundle** and `data-bs-*` attributes.

## Why it matters
- Components are tested, responsive, and accessible out of the box.
- `data-bs-*` attributes enable behavior **without writing JavaScript**.
- Knowing the markup contract avoids "why doesn't my modal open?" bugs.

---

## Interactive components need the JS bundle
```html
<!-- Put before </body> -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
```
`bundle` includes Popper (needed for dropdowns, tooltips, popovers).
```mermaid
flowchart LR
    Attr["data-bs-toggle / data-bs-target"] --> JS["Bootstrap JS"]
    JS --> Component["Open / close / animate component"]
    NoJS["No bundle → static markup only"] --> Broken["Nothing interactive works"]
```

---

## Buttons
```html
<button class="btn btn-primary">Primary</button>
<button class="btn btn-outline-secondary">Outline</button>
<button class="btn btn-danger btn-sm">Small danger</button>
<a href="#" class="btn btn-dark btn-lg">Link button</a>
<button class="btn btn-primary" disabled>Disabled</button>
```
Variants: `primary secondary success danger warning info light dark link`
plus `btn-outline-*`. Sizes: `btn-sm`, `btn-lg`. Toggle states use
`data-bs-toggle="button"` with `.active`:
```html
<button class="btn btn-primary" data-bs-toggle="button">Toggle</button>
<button class="btn-group" role="group">
  <input type="checkbox" class="btn-check" id="a" autocomplete="off">
  <label class="btn btn-outline-primary" for="a">Option</label>
</button>
```

---

## Cards
```html
<div class="card" style="width: 18rem;">
  <img src="pen.png" class="card-img-top" alt="Pen">
  <div class="card-body">
    <h5 class="card-title">Pen</h5>
    <p class="card-text">A smooth blue pen.</p>
    <a href="#" class="btn btn-primary">Buy</a>
  </div>
  <ul class="list-group list-group-flush">
    <li class="list-group-item">Ink: blue</li>
  </ul>
</div>
```
Layouts: `card-group` (equal height, joined), `row row-cols-*` (responsive
grid of cards), `h-100` to equalize heights.

---

## Navbar (responsive + collapsible)
```html
<nav class="navbar navbar-expand-lg bg-body-tertiary">
  <div class="container">
    <a class="navbar-brand" href="/">Shop</a>
    <button class="navbar-toggler" type="button"
            data-bs-toggle="collapse" data-bs-target="#nav"
            aria-controls="nav" aria-expanded="false" aria-label="Toggle navigation">
      <span class="navbar-toggler-icon"></span>
    </button>
    <div class="collapse navbar-collapse" id="nav">
      <ul class="navbar-nav ms-auto">
        <li class="nav-item"><a class="nav-link active" href="#">Home</a></li>
        <li class="nav-item dropdown">
          <a class="nav-link dropdown-toggle" href="#"
             data-bs-toggle="dropdown">Products</a>
          <ul class="dropdown-menu">
            <li><a class="dropdown-item" href="#">Pens</a></li>
            <li><hr class="dropdown-divider"></li>
            <li><a class="dropdown-item" href="#">Ink</a></li>
          </ul>
        </li>
      </ul>
    </div>
  </div>
</nav>
```
- `navbar-expand-lg` = collapse below `lg`.
- `ms-auto` pushes links to the right.

---

## Modal
```html
<button class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#myModal">
  Open
</button>

<div class="modal fade" id="myModal" tabindex="-1" aria-hidden="true">
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content">
      <div class="modal-header">
        <h5 class="modal-title">Title</h5>
        <button type="button" class="btn-close" data-bs-dismiss="modal"
                aria-label="Close"></button>
      </div>
      <div class="modal-body">Content…</div>
      <div class="modal-footer">
        <button class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
        <button class="btn btn-primary">Save</button>
      </div>
    </div>
  </div>
</div>
```

### Modal programmatically
```js
const modal = new bootstrap.Modal('#myModal', { backdrop: 'static', keyboard: false });
modal.show();
modal.hide();
modal.addEventListener('hidden.bs.modal', () => { /* cleanup */ });
```
Sizes: `modal-sm`, `modal-lg`, `modal-xl`, `modal-fullscreen*`.
`.fade` adds animation; `tabindex="-1"` enables focus handling.

---

## Dropdown
```html
<div class="dropdown">
  <button class="btn btn-secondary dropdown-toggle" data-bs-toggle="dropdown">
    Menu
  </button>
  <ul class="dropdown-menu">
    <li><a class="dropdown-item" href="#">Action</a></li>
    <li><a class="dropdown-item disabled" href="#">Disabled</a></li>
  </ul>
</div>
```

---

## Alerts & Toasts
```html
<div class="alert alert-warning alert-dismissible fade show" role="alert">
  Warning message
  <button class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
</div>

<div class="toast-container position-fixed bottom-0 end-0 p-3">
  <div class="toast show" role="alert" aria-live="assertive" aria-atomic="true">
    <div class="toast-header"><strong class="me-auto">Saved</strong></div>
    <div class="toast-body">Your changes were saved.</div>
  </div>
</div>
```

---

## Accordion
```html
<div class="accordion" id="faq">
  <div class="accordion-item">
    <h2 class="accordion-header">
      <button class="accordion-button" data-bs-toggle="collapse"
              data-bs-target="#a1" aria-expanded="true">Q1</button>
    </h2>
    <div id="a1" class="accordion-collapse collapse show"
         data-bs-parent="#faq">
      <div class="accordion-body">Answer 1</div>
    </div>
  </div>
</div>
```
`data-bs-parent` enforces one-open-at-a-time behavior.

---

## Carousel
```html
<div id="hero" class="carousel slide" data-bs-ride="carousel">
  <div class="carousel-inner">
    <div class="carousel-item active"><img src="1.jpg" class="d-block w-100" alt=""></div>
    <div class="carousel-item"><img src="2.jpg" class="d-block w-100" alt=""></div>
  </div>
  <button class="carousel-control-prev" data-bs-target="#hero" data-bs-slide="prev">‹</button>
  <button class="carousel-control-next" data-bs-target="#hero" data-bs-slide="next">›</button>
</div>
```

---

## Tables
```html
<table class="table table-striped table-hover table-responsive">
  <thead><tr><th scope="col">#</th><th scope="col">Name</th></tr></thead>
  <tbody><tr><td>1</td><td>Pen</td></tr></tbody>
</table>
```
Variants: `table-bordered`, `table-borderless`, `table-sm`, `table-dark`,
`table-responsive` (wrap in a div for horizontal scroll).

---

## Forms
```html
<div class="mb-3">
  <label for="email" class="form-label">Email</label>
  <input type="email" class="form-control" id="email" required>
  <div class="form-text">We never share your email.</div>
  <div class="invalid-feedback">Please enter a valid email.</div>
</div>
<div class="form-check">
  <input class="form-check-input" type="checkbox" id="terms">
  <label class="form-check-label" for="terms">Accept terms</label>
</div>
<select class="form-select">…</select>
<button class="btn btn-success">Submit</button>
```
Add `.was-validated`/`:invalid` for validation styling. Use
`input-group` for addons, `form-floating` for floating labels.

---

## Other components quick reference
| Component | Trigger / class |
|-----------|-----------------|
| Offcanvas | `.offcanvas`, `data-bs-toggle="offcanvas"` |
| Collapse | `.collapse`, `data-bs-toggle="collapse"` |
| Tooltip | `data-bs-toggle="tooltip"` (init via JS) |
| Popover | `data-bs-toggle="popover"` (init via JS) |
| Pagination | `.pagination`, `.page-item`, `.page-link` |
| Badge | `.badge`, `.rounded-pill`, `.text-bg-primary` |
| Progress | `.progress`, `.progress-bar` |
| Spinner | `.spinner-border`, `.spinner-grow` |
| List group | `.list-group`, `.list-group-item` |
| Breadcrumb | `.breadcrumb`, `.breadcrumb-item` |

### Tooltips/popovers must be initialized
```js
document.querySelectorAll('[data-bs-toggle="tooltip"]')
  .forEach(el => new bootstrap.Tooltip(el));
```

---

## Events (JS integration)
Components emit namespaced events you can hook:
```js
const el = document.getElementById('myModal');
el.addEventListener('show.bs.modal', () => {});
el.addEventListener('hidden.bs.modal', () => {});
```
Pattern: `{show|shown|hide|hidden|slide|slid}.bs.{component}`.

## Common Pitfalls
- Forgetting the JS bundle → no modal/dropdown/collapse behavior.
- Not initializing tooltips/popovers (they need JS).
- Using `href` instead of `data-bs-target` inconsistently.
- Missing `aria-*`/labels (breaks accessibility).
- Nesting `.modal` inside a transformed/overflow-hidden ancestor (clipping).
- Conflicting custom CSS specificities overriding component styles.

## Revision Points
1. Interactive components require `bootstrap.bundle.min.js`.
2. `data-bs-toggle` + `data-bs-target` wire behavior without JS.
3. Modals/toasts/offcanvas use namespaced `.bs.*` events for hooks.
4. Tooltips/popovers need explicit JS initialization.
5. Keep accessibility attributes (`role`, `aria-*`, labels).

## Practice Exercises

1. **Basic — Dismissible alert and badge.** 
   ```html
   <div class="alert alert-success alert-dismissible fade show" role="alert">
     Saved <span class="badge text-bg-success ms-2">OK</span>
     <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
   </div>
   ```
   Expected: alert renders green with a badge; clicking the close button removes it (JS bundle required).

2. **Intermediate — Accordion FAQ.** 
   ```html
   <div class="accordion" id="faq">
     <div class="accordion-item">
       <h2 class="accordion-header"><button class="accordion-button" data-bs-toggle="collapse" data-bs-target="#q1">What is Bootstrap?</button></h2>
       <div id="q1" class="accordion-collapse collapse show" data-bs-parent="#faq"><div class="accordion-body">A CSS framework.</div></div>
     </div>
   </div>
   ```
   Expected: clicking the header toggles the panel; with multiple items sharing `data-bs-parent`, only one stays open.

3. **Challenge — Modal with JS event hook.** 
   ```html
   <button class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#m">Open</button>
   <div class="modal fade" id="m" tabindex="-1"><div class="modal-dialog"><div class="modal-content">
     <div class="modal-body">Hello</div></div></div></div>
   <script>
     document.getElementById('m').addEventListener('hidden.bs.modal', () => console.log('closed'));
   </script>
   ```
   Expected: modal opens/closes normally and the console prints `closed` each time it is dismissed.
