# 05 - Semantic HTML & Accessibility (a11y) — Practice

Source: [05 - Semantic HTML & Accessibility (a11y)](../../html/Notes/05-semantics-accessibility.md)

## Practice Exercises

1. **Basic — Landmark layout.** Create a page using `<header>`, `<nav>`, `<main>`, `<article>`, `<aside>`, and `<footer>` with one `h1` and ordered lower-level headings. Expected: landmarks form a clear outline that assistive tech can navigate by region/heading.
2. **Intermediate — Keyboard and ARIA basics.** Add a "Skip to content" link, a visible `:focus-visible` style, and a button that toggles a menu using `aria-expanded` and `aria-controls`. Expected: keyboard users can skip nav, see focus, and hear/see the expanded/collapsed state.
3. **Challenge — Accessible card section.** Build a small blog listing where each post is an `<article>` with a linked heading, an image with correct `alt`, and a `<time datetime="...">`; include an `aria-live="polite"` status area for "Saved" messages. Expected: screen readers announce structure/content correctly and dynamic status updates are announced without moving focus.
