# 04 - Responsive Design: Flexbox, Grid & Media Queries — Practice

Source: [04 - Responsive Design: Flexbox, Grid & Media Queries](../../css/notes/04-responsive-flexbox-grid.md)

## Practice Exercises

1. **Basic — Mobile-first padding.** Start with `.card { padding: 1rem; }` and add `@media (min-width: 640px) { .card { padding: 1.5rem; } }`. Expected: `1rem` below 640px and `1.5rem` above.
2. **Intermediate — Auto-fit gallery.** Lay out six cards with `grid-template-columns: repeat(auto-fit, minmax(240px, 1fr))`. Expected: 1/2/3+ columns as the viewport grows, with no horizontal scroll.
3. **Challenge — Responsive page shell.** Use `grid-template-areas` for sidebar/main/footer, collapse to one column under 768px, and add a `<picture>`/`srcset` hero. Expected: two columns on desktop, stacked on mobile, and the correct image loaded.
