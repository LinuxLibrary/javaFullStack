# 07 - Custom Properties, Functions & Modern CSS

## Overview
Modern CSS goes far beyond static rules: **custom properties** (CSS variables)
enable theming and runtime values, **math functions** (`calc`, `clamp`,
`min`, `max`) create fluid layouts, and newer features like **`:has()`**,
**container queries**, **nesting**, and **cascade layers** reshape how we
author stylesheets. This note covers the practical modern toolkit.

## Why it matters
- Design tokens via variables keep themes consistent and switchable.
- `clamp()` enables fluid typography without dozens of media queries.
- Container queries make components truly reusable and responsive.
- Cascade layers give explicit control over the cascade — fewer `!important`.

---

## Custom properties (CSS variables)

```css
:root {
  --color-brand: #2563eb;
  --color-surface: #ffffff;
  --radius: 8px;
  --space: 1rem;
  --font-body: system-ui, -apple-system, sans-serif;
}

.button {
  background: var(--color-brand);
  padding: var(--space);
  border-radius: var(--radius);
  font-family: var(--font-body);
}
```

### Fallbacks
```css
color: var(--text-color, #111);      /* fallback if undefined */
```

### Key properties
- **Inherited** by default (unlike normal properties) — children see them.
- **Runtime-dynamic**: set/read via JS with `el.style.setProperty('--x', v)`.
- **Scoped by the cascade**: define on any selector, override for a subtree.
- Can hold **any value**, including partial values used with `calc`:
  ```css
  :root { --gap: 8px; }
  .grid { gap: calc(var(--gap) * 2); }
  ```

### Theming pattern
```css
:root            { --bg: #fff; --fg: #111; }
[data-theme="dark"] { --bg: #0b0f19; --fg: #e5e7eb; }

body { background: var(--bg); color: var(--fg); }
```
```mermaid
flowchart TD
    Root[":root tokens"] --> Light["[data-theme=light]"]
    Root --> Dark["[data-theme=dark]"]
    Light --> Components["Components use var(--bg)/var(--fg)"]
    Dark --> Components
```

### Variables vs preprocessor variables (Sass)
| Aspect | CSS custom properties | Sass variables |
|--------|----------------------|----------------|
| Evaluated | runtime (browser) | compile time |
| Changeable live | yes (JS, media queries) | no |
| Inherit in cascade | yes | no |
| Best for | theming, dynamic values | build-time constants |

---

## Math & fluid functions

```css
.sidebar { width: calc(100% - 240px); }
.title   { font-size: clamp(1.5rem, 2.5vw + 1rem, 3rem); }
.box     { width: min(90vw, 800px); }
.pad     { padding: max(1rem, 2vw); }
```

### `clamp(min, preferred, max)`
The fluid-typography workhorse — never smaller than `min`, never larger than
`max`, scales between via the preferred value.

```mermaid
flowchart LR
    Min["1.5rem lower bound"] --> Preferred["2.5vw + 1rem grows with viewport"] --> Max["3rem upper bound"]
```

| Function | Purpose |
|----------|---------|
| `calc()` | mix units, arithmetic |
| `min()` | smallest of the set |
| `max()` | largest of the set |
| `clamp()` | bound a value between min and max |
| `round()`, `mod()`, `abs()` | newer numeric helpers |

> Whitespace around `+` and `-` in `calc()` is **required**:
> `calc(100%-2rem)` is invalid; write `calc(100% - 2rem)`.

---

## Logical properties
Instead of physical `top/right/bottom/left`, logical properties adapt to
writing direction (LTR, RTL, vertical):

```css
.card {
  margin-inline: auto;      /* left/right in horizontal writing */
  padding-block: 1rem;      /* top/bottom */
  border-inline-start: 4px solid;
  inset-inline-start: 0;
}
```
Physical: `margin-left`; logical: `margin-inline-start`. Prefer logical for
internationalization.

---

## `:has()` — the "parent selector"
Styles an element based on its **descendants** (or siblings):

```css
/* Card is highlighted only if it contains an image */
.card:has(img) { padding: 0; }

/* Form field error styling driven by invalid input */
.field:has(input:invalid) { border-color: crimson; }

/* Navigation container styles when a link is active */
nav:has(a[aria-current="page"]) { box-shadow: 0 1px 0 var(--line); }
```

---

## Container queries
Media queries respond to the **viewport**; container queries respond to the
**size of a parent container** — enabling truly reusable components.

```css
.card-wrapper {
  container-type: inline-size;
  container-name: card;
}

@container card (min-width: 400px) {
  .card { display: grid; grid-template-columns: 120px 1fr; }
}
```

```mermaid
flowchart TD
    Wrapper["Container (inline-size)"] --> Small["< 400px: stacked"]
    Wrapper --> Large[">= 400px: side-by-side"]
```

- `container-type: inline-size` establishes a query container on the inline axis.
- Units `cqw`, `cqh`, `cqi` are relative to the query container.
- Great for design systems where the component doesn't know the page layout.

---

## Nesting
Native CSS nesting removes the need for a preprocessor for simple cases:

```css
.card {
  padding: 1rem;

  & .title { font-weight: 600; }
  &:hover { box-shadow: 0 4px 12px rgb(0 0 0 / 0.1); }
  @media (min-width: 640px) { padding: 1.5rem; }
}
```
`&` refers to the parent selector. Nesting keeps specificity via `&`; avoid
nesting too deeply.

---

## Cascade layers (`@layer`)
Layers let you declare precedence **explicitly**, independent of specificity:

```css
@layer reset, base, components, utilities;

@layer reset {
  * { margin: 0; box-sizing: border-box; }
}
@layer base {
  a { color: blue; }
}
@layer utilities {
  .text-red { color: red; }   /* wins over base regardless of specificity */
}
```
Layer order decides the winner first; specificity only matters **within** a
layer. Later layers beat earlier layers.

```mermaid
flowchart LR
    Reset["reset"] --> Base["base"] --> Components["components"] --> Utilities["utilities"]
    Utilities -.-> Win["later layer wins"]
```

---

## Modern color
```css
:root {
  --brand: oklch(0.62 0.18 260);      /* perceptually uniform */
  --brand-soft: color-mix(in oklch, var(--brand) 20%, white);
}
.box { color: rgb(37 99 235 / 0.8); } /* space syntax + alpha */
```
- `oklch()`/`oklab()` give perceptually even lightness.
- `color-mix()` blends two colors in a chosen space.
- `color()` / `light-dark()` support wide-gamut and theme-aware colors.

---

## Other modern niceties
| Feature | Use |
|---------|-----|
| `aspect-ratio` | responsive boxes: `aspect-ratio: 16 / 9;` |
| `gap` in flexbox | spacing without margin hacks |
| `accent-color` | theme form controls |
| `scroll-snap` | native carousels |
| `:focus-visible` | keyboard-only focus rings |
| `text-wrap: balance` | nicer heading line breaks |
| `prefers-color-scheme` | dark mode via media query |
| `@supports` | feature detection for progressive enhancement |

```css
@supports (display: grid) {
  .layout { display: grid; }
}
```

---

## Common Pitfalls
- Missing spaces around `+`/`-` inside `calc()`.
- Assuming custom properties don't inherit (they do).
- Trying to animate a custom property without registering it
  (`@property` enables typed, animatable custom properties).
- Over-nesting, which bloats output and complicates specificity.
- Using container queries without setting `container-type` on the parent.
- Expecting `@layer` to override inline styles (it can't).
- Forgetting logical properties when supporting RTL languages.

## Revision Points
1. Custom properties inherit, are runtime, and scope via the cascade.
2. `clamp(min, preferred, max)` powers fluid, media-query-free sizing.
3. `:has()` styles parents based on children.
4. Container queries size components by their container, not the viewport.
5. `@layer` controls precedence before specificity.
6. Prefer logical properties and modern color functions for global reach.

## Practice Exercises

1. **Basic — Design tokens.** Define `--brand` and `--space` on `:root`, then style a button with `var(--brand)` and `var(--space, 1rem)`. Expected: a themed button, with fallback spacing when the token is removed.
2. **Intermediate — Theme switch.** Override `--bg`/`--fg` under `[data-theme="dark"]` and toggle the attribute on `<html>`. Expected: colors switch instantly with no duplicated component rules.
3. **Challenge — Container-aware card.** Give a wrapper `container-type: inline-size`, switch the card to two columns at `@container (min-width: 400px)`, use a `clamp()` heading, and order styles with `@layer`. Expected: the card reflows by container width, the heading scales fluidly, and the utilities layer wins.
