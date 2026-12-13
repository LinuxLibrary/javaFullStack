# 04 - Responsive Design: Flexbox, Grid & Media Queries

## Overview
Responsive design makes layouts adapt to different screen sizes. The modern
toolkit is **Flexbox** (1D layout), **CSS Grid** (2D layout), **media queries**
(breakpoints), and relative units. Mobile-first is the standard approach.

## Diagram — Responsive breakpoints
```mermaid
flowchart LR
    Mobile["< 640px<br/>1 column"] --> Tablet["640–1024px<br/>2 columns"]
    Tablet --> Desktop["> 1024px<br/>3+ columns"]
```

## Viewport meta tag
```html
<meta name="viewport" content="width=device-width, initial-scale=1">
```

## Relative units
| Unit | Relative to |
|------|-------------|
| `%` | Parent |
| `em` | Parent font size |
| `rem` | Root font size |
| `vw`/`vh` | Viewport |
| `fr` | Grid free space |

Prefer `rem` for typography and `fr`/`%` for layout.

## Flexbox
Flexbox lays out items along a main axis, with wrapping and alignment.
```css
.container {
    display: flex;
    flex-direction: row;       /* or column */
    justify-content: space-between; /* main axis */
    align-items: center;       /* cross axis */
    gap: 1rem;
    flex-wrap: wrap;
}

.item { flex: 1 1 200px; }     /* grow shrink basis */
```

### Flexbox axes
```mermaid
flowchart LR
    subgraph Row
        direction LR
        A1[item 1] --- A2[item 2] --- A3[item 3]
    end
    Main["main axis → justify-content"]
    Cross["cross axis ↓ align-items"]
```

| Property | Axis |
|----------|------|
| `justify-content` | main |
| `align-items` | cross |
| `flex-direction` | axis direction |
| `gap` | spacing |

## CSS Grid
Grid handles two-dimensional layouts with rows and columns.
```css
.grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
    gap: 1rem;
}

.layout {
    display: grid;
    grid-template-columns: 240px 1fr;
    grid-template-areas:
        "sidebar main"
        "footer  footer";
}
```

### Grid areas
```mermaid
flowchart TD
    subgraph Layout
        Sidebar["sidebar"] --- Main["main"]
        Main --- Footer["footer"]
    end
```

```css
.sidebar { grid-area: sidebar; }
.main    { grid-area: main; }
.footer  { grid-area: footer; }
```

## Flexbox vs Grid
| Aspect | Flexbox | Grid |
|--------|---------|------|
| Dimensions | 1D | 2D |
| Best for | Navbars, rows | Page layouts, galleries |
| Alignment | Powerful 1D | Powerful 2D |
| Content vs layout | Content-driven | Layout-driven |

## Media queries
```css
/* mobile-first */
.card { padding: 1rem; }

@media (min-width: 640px) {
    .card { padding: 1.5rem; }
}

@media (min-width: 1024px) {
    .grid { grid-template-columns: repeat(3, 1fr); }
}
```

### Common breakpoints
| Name | Width |
|------|-------|
| sm | 640px |
| md | 768px |
| lg | 1024px |
| xl | 1280px |

## Responsive images
```html
<img srcset="small.jpg 480w, large.jpg 1080w"
     sizes="(max-width: 600px) 480px, 1080px"
     src="fallback.jpg" alt="Product">

<picture>
    <source media="(min-width: 800px)" srcset="wide.webp">
    <img src="narrow.jpg" alt="Product">
</picture>
```

## Responsive navigation pattern
```css
.nav { display: flex; justify-content: space-between; }
@media (max-width: 768px) {
    .nav-links { display: none; }
    .menu-toggle { display: block; }
}
```

## Accessibility & responsiveness
- Ensure tap targets ≥ 44px.
- Respect `prefers-reduced-motion`.
- Test with keyboard and screen readers.
- Use `clamp()` for fluid typography:
```css
h1 { font-size: clamp(1.5rem, 4vw, 3rem); }
```

## Common Pitfalls
- Fixed pixel widths breaking small screens.
- Forgetting the viewport meta tag.
- Overusing `!important` instead of proper specificity.
- Nesting flexbox/grid without understanding axes.
- Hiding content on mobile instead of restructuring.

## Revision Points
1. Mobile-first with `min-width` media queries.
2. Flexbox = 1D; Grid = 2D.
3. Prefer `rem`, `fr`, `%`, and `clamp()`.
4. `grid-template-areas` creates readable layouts.
5. Test across breakpoints and devices.

## Practice Exercises

1. **Basic — Mobile-first padding.** Start with `.card { padding: 1rem; }` and add `@media (min-width: 640px) { .card { padding: 1.5rem; } }`. Expected: `1rem` below 640px and `1.5rem` above.
2. **Intermediate — Auto-fit gallery.** Lay out six cards with `grid-template-columns: repeat(auto-fit, minmax(240px, 1fr))`. Expected: 1/2/3+ columns as the viewport grows, with no horizontal scroll.
3. **Challenge — Responsive page shell.** Use `grid-template-areas` for sidebar/main/footer, collapse to one column under 768px, and add a `<picture>`/`srcset` hero. Expected: two columns on desktop, stacked on mobile, and the correct image loaded.
