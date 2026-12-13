# 02 - Bootstrap Grid & Layout

## Overview
Bootstrap's grid is a **12-column, mobile-first, flexbox-based** system. You
place content in containers, wrap columns in rows, and assign column widths per
breakpoint. Understanding the container → row → column contract and the
breakpoint suffixes is the key to predictable responsive layouts.

## Why it matters
- The grid is the single most-used Bootstrap feature.
- Correct nesting (container → row → col) prevents alignment and overflow bugs.
- Breakpoint suffixes let one markup serve every screen size.

---

## The anatomy: container → row → column
```mermaid
flowchart TD
    Container[".container / .container-fluid"] --> Row[".row (flex, negative gutters)"]
    Row --> Col1[".col-12 .col-md-6"]
    Row --> Col2[".col-12 .col-md-6"]
    Col1 --> Content1["content"]
    Col2 --> Content2["content"]
```

Rules:
1. Columns **must** be direct children of a `.row`.
2. A `.row` **must** live in a container (or full-width wrapper).
3. Column classes only apply to direct children of the row.
4. Every row uses flexbox with negative margins to offset gutters.

---

## Containers
| Class | Behavior |
|-------|----------|
| `.container` | Fixed max-width, centered, per breakpoint |
| `.container-fluid` | 100% width at all sizes |
| `.container-{bp}` | Fluid below breakpoint, fixed at/above it |
| `.container-{bp}-fluid` | Fixed below, fluid at/above |

```html
<div class="container">...</div>          <!-- responsive fixed -->
<div class="container-fluid">...</div>    <!-- always full width -->
<div class="container-lg">...</div>       <!-- fixed from lg up -->
```

> Do not nest `.container` inside `.container`; use rows/cols or plain divs.

---

## Breakpoints
Bootstrap 5 breakpoints (mobile-first: classes apply at that width **and up**):

| Suffix | Min width | Typical device |
|--------|-----------|----------------|
| (none) | < 576px | phones |
| `sm` | ≥ 576px | large phones |
| `md` | ≥ 768px | tablets |
| `lg` | ≥ 992px | desktops |
| `xl` | ≥ 1200px | large desktops |
| `xxl` | ≥ 1400px | very large screens |

```mermaid
flowchart LR
    xs["< 576"] --> sm["≥ 576"] --> md["≥ 768"] --> lg["≥ 992"] --> xl["≥ 1200"] --> xxl["≥ 1400"]
```

---

## Column sizing

### Auto vs explicit
```html
<div class="row">
  <div class="col">Auto — shares space equally</div>
  <div class="col">Auto</div>
  <div class="col">Auto</div>
</div>

<div class="row">
  <div class="col-4">4/12</div>
  <div class="col-8">8/12</div>
</div>
```

### Responsive stacking
```html
<div class="row">
  <div class="col-12 col-md-6 col-lg-4">Card</div>
  <div class="col-12 col-md-6 col-lg-4">Card</div>
  <div class="col-12 col-md-6 col-lg-4">Card</div>
</div>
```
- Full width on phones (`col-12`)
- Two per row on tablets (`col-md-6`)
- Three per row on desktops (`col-lg-4`)

```mermaid
flowchart TD
    Phone["col-12 → stacked"] --> Tablet["col-md-6 → 2 up"]
    Tablet --> Desktop["col-lg-4 → 3 up"]
```

### Auto-width content columns
```html
<div class="row">
  <div class="col-auto">Label (fits content)</div>
  <div class="col">Input (grows)</div>
</div>
```
`.col-auto` sizes to content; `.col` takes remaining space — perfect for label +
input or sidebar-free layouts.

### Row columns (responsive)
`row-cols-*` sets a per-row count without per-column classes:
```html
<div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-3">
  <div class="col">…</div>
  <div class="col">…</div>
  <div class="col">…</div>
</div>
```

---

## Gutters
Gutters are the space between columns, controlled by `g-*`, `gx-*`, `gy-*`:
```html
<div class="row g-3 gx-lg-5 gy-2"> ... </div>
```
| Class | Purpose |
|-------|---------|
| `g-0`..`g-5` | both axes |
| `gx-*` | horizontal gutter only |
| `gy-*` | vertical gutter only |

Gutter values map to spacing scale: `0`, `1` (0.25rem), `2` (0.5rem),
`3` (1rem), `4` (1.5rem), `5` (3rem).

```mermaid
flowchart LR
    Row[".row.g-3"] -->|padding| Col["col"] 
    Col -->|padding creates gutter| Inner["content"]
```

---

## Alignment (flex utilities on rows/cols)
Because rows are flex containers, flex utilities work directly:

| Goal | Class |
|------|-------|
| Horizontal | `justify-content-start/center/end/between/around/evenly` |
| Vertical (row) | `align-items-start/center/end/stretch` |
| Self-align one col | `align-self-*` |
| Column → row direction | `flex-md-row`, `flex-column` |
| Reorder | `order-*`, `order-md-*` |
| Offset | `offset-md-2` |

```html
<div class="row align-items-center justify-content-between">
  <div class="col-md-6">Left</div>
  <div class="col-md-auto">Right</div>
</div>
```

### Offsetting
```html
<div class="row">
  <div class="col-md-4 offset-md-4">Centered 4/12 block</div>
</div>
```

---

## Nesting
You **can** nest rows inside columns (but not inside rows directly):
```html
<div class="row">
  <div class="col-md-8">
    <div class="row">
      <div class="col-6">Nested</div>
      <div class="col-6">Nested</div>
    </div>
  </div>
  <div class="col-md-4">Sidebar</div>
</div>
```
Nested rows re-apply gutters; use `g-0`/`gx-*` to control them.

---

## Common layout recipes

**Sidebar + main (responsive):**
```html
<div class="container-fluid">
  <div class="row min-vh-100">
    <aside class="col-12 col-md-3 col-lg-2 bg-dark text-white p-3">Nav</aside>
    <main class="col-12 col-md-9 col-lg-10 p-4">Content</main>
  </div>
</div>
```

**Card grid:**
```html
<div class="row row-cols-1 row-cols-sm-2 row-cols-lg-3 g-4">
  <div class="col"><div class="card">…</div></div>
</div>
```

**Holy grail:**
```html
<div class="d-flex flex-column min-vh-100">
  <header class="p-3 bg-light">Header</header>
  <div class="d-flex flex-grow-1">
    <nav class="p-3">Sidebar</nav>
    <main class="flex-grow-1 p-3">Main</main>
  </div>
  <footer class="p-3 bg-light">Footer</footer>
</div>
```

---

## How the grid actually works
```mermaid
flowchart LR
    Row[".row"] -->|display: flex| Wrap["flex-wrap: wrap"]
    Wrap --> Col[".col-*"]
    Col -->|width: calc%| Width["width set by n/12"]
    Row -->|negative margin| Neg["offsets gutter padding"]
```
- `.row` is `display:flex; flex-wrap:wrap;` with negative side margins.
- Each `.col-*` has horizontal padding equal to half the gutter.
- Widths are `percentage(n/12)` computed per breakpoint.
- `.col` grows via `flex: 1 0 0%`.

## Common Pitfalls
- Putting columns outside a `.row` (grid classes need the row context).
- Nesting `.container` inside `.container`.
- Forgetting breakpoint suffixes (classes are mobile-first, apply "and up").
- Mixing Bootstrap 4 (`col-xs-*`, `ml-*`) with Bootstrap 5 (`ms-*`).
- Using fixed pixel widths instead of column classes.
- Adding gutters via `margin` instead of `g-*` (breaks row alignment).
- Row height not stretching: use `align-items-stretch` (default) or `h-100`.

## Revision Points
1. Structure: container → row → column, always.
2. 12 columns; suffixes apply at that breakpoint **and up**.
3. `.col` = grow; `.col-auto` = content width; `.col-N` = fixed fraction.
4. Gutters via `g-*`, `gx-*`, `gy-*`.
5. Rows are flex; use alignment/reorder utilities directly.
6. Use `row-cols-*` for uniform card grids.

## Practice Exercises

1. **Basic — Two-column responsive layout.** 
   ```html
   <div class="container">
     <div class="row">
       <div class="col-12 col-md-8 bg-light p-3">Main</div>
       <div class="col-12 col-md-4 bg-secondary text-white p-3">Sidebar</div>
     </div>
   </div>
   ```
   Expected: sidebar stacks under main on mobile, sits as a 4/12 right column from `md` upward.

2. **Intermediate — Centered block with offsets/gutters.** 
   ```html
   <div class="container">
     <div class="row g-4 justify-content-center">
       <div class="col-md-4 offset-md-0">A</div>
       <div class="col-md-4">B</div>
     </div>
   </div>
   ```
   Expected: two 4-column blocks centered with a visible gutter; on mobile they stack full-width.

3. **Challenge — Nested grid for a dashboard.** 
   ```html
   <div class="row">
     <div class="col-lg-8">
       <div class="row row-cols-1 row-cols-sm-2 g-3">
         <div class="col"><div class="card p-3">Metric 1</div></div>
         <div class="col"><div class="card p-3">Metric 2</div></div>
       </div>
     </div>
     <aside class="col-lg-4"><div class="card p-3 h-100">Activity</div></aside>
   </div>
   ```
   Expected: metric cards form a 2-up grid inside the main 8/12 area; the activity panel fills the 4/12 aside at `lg+` and stacks below on small screens.
