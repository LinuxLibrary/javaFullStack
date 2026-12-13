# 05 - Semantic HTML & Accessibility (a11y)

## Overview
**Semantic HTML** uses elements that describe the *meaning* of content
(`<nav>`, `<main>`, `<article>`) rather than generic containers (`<div>`).
**Accessibility** (a11y) ensures people with disabilities — using screen
readers, keyboards, magnification, or voice control — can use the page.
Semantics is the foundation of a11y.

## Why it matters
- Screen readers rely on semantics (landmarks, headings, labels).
- Search engines reward well-structured content.
- Keyboard-only users need focusable, operable controls.
- Accessibility is often a legal requirement (WCAG, ADA, EN 301 549).
- Semantic markup is easier to maintain and style.

## Page landmarks (layout)
```html
<body>
    <a class="skip-link" href="#main">Skip to content</a>

    <header>
        <nav aria-label="Primary">
            <ul>
                <li><a href="/">Home</a></li>
                <li><a href="/products">Products</a></li>
            </ul>
        </nav>
    </header>

    <main id="main">
        <article>
            <h1>Article title</h1>
            <section aria-labelledby="features-heading">
                <h2 id="features-heading">Features</h2>
                …
            </section>
        </article>

        <aside aria-label="Related links">
            …
        </aside>
    </main>

    <footer>
        <p>&copy; 2026 Shop</p>
    </footer>
</body>
```

## Landmark elements
| Element | Role | Purpose |
|---------|------|---------|
| `<header>` | `banner` | Site/page header (top-level) |
| `<nav>` | `navigation` | Navigation links |
| `<main>` | `main` | Primary content (one per page) |
| `<section>` | `region` (if labeled) | Thematic grouping |
| `<article>` | `article` | Self-contained content |
| `<aside>` | `complementary` | Tangential content |
| `<footer>` | `contentinfo` | Footer |
| `<form>` | `form` (if labeled) | Form region |

```mermaid
flowchart TD
    Header["header (banner)"] --> Nav["nav (navigation)"]
    Main["main"] --> Article["article"]
    Article --> Section["section"]
    Main --> Aside["aside (complementary)"]
    Footer["footer (contentinfo)"]
```

## `section` vs `article` vs `div`
| Element | Use when… |
|---------|-----------|
| `<section>` | A thematic grouping, usually with a heading |
| `<article>` | Content that makes sense standalone (post, card, comment) |
| `<div>` | No semantic meaning; purely for styling/layout |
| `<aside>` | Related but not central content |
| `<figure>` | Self-contained media/diagram with optional caption |

> Rule: If you add an `aria-label` or heading, it probably deserves a `<section>`
> rather than a `<div>`.

## Text semantics recap
- Headings create an outline; use `h1`→`h6` in order.
- `<strong>`/`<em>` convey importance/emphasis.
- `<time datetime="…">` for dates.
- `<abbr title="…">` for abbreviations.
- `<mark>` for highlighted relevance.

## Accessibility (a11y) principles — WCAG POUR
```mermaid
flowchart TD
    P["Perceivable"] --> A11y[Accessible]
    O["Operable"] --> A11y
    U["Understandable"] --> A11y
    R["Robust"] --> A11y
```
| Principle | Meaning | Examples |
|-----------|---------|----------|
| **P**erceivable | Info available to senses | Alt text, captions, contrast |
| **O**perable | Usable via keyboard etc. | Focus, no traps, enough time |
| **U**nderstandable | Predictable, clear | Labels, error messages |
| **R**obust | Works with assistive tech | Valid semantics, ARIA |

## Keyboard accessibility
- All interactive elements must be reachable and operable by keyboard.
- Use native elements (`<button>`, `<a>`, `<input>`) — they are focusable and
  keyboard-operable by default.
- Visible focus indicator (never `outline: none` without a replacement).
- Logical tab order (matches visual order).
- No keyboard traps (except intentional, escapable modals).
- Provide skip links.

```css
:focus-visible {
    outline: 3px solid #6d28d9;
    outline-offset: 2px;
}
```

### Avoid clickable `<div>`s
```html
<!-- ❌ not keyboard accessible -->
<div onclick="save()">Save</div>

<!-- ✅ native semantics -->
<button type="button" onclick="save()">Save</button>
```
If you must use a non-native element, add `role="button"`, `tabindex="0"`, and
key handlers — but prefer native elements.

## ARIA (Accessible Rich Internet Applications)
ARIA adds semantics to custom widgets. **Rule: prefer native HTML; use ARIA only
when necessary.**

### The five rules of ARIA
1. Use native HTML instead of ARIA when possible.
2. Do not change native semantics unnecessarily.
3. All interactive ARIA controls must be keyboard operable.
4. Do not use `role="presentation"`/`aria-hidden` on focusable elements.
5. Every interactive element needs an accessible name.

### Common ARIA attributes
| Attribute | Purpose |
|-----------|---------|
| `role` | Override/augment semantics |
| `aria-label` | Accessible name (string) |
| `aria-labelledby` | Name from another element's id |
| `aria-describedby` | Additional description |
| `aria-hidden` | Hide from assistive tech |
| `aria-expanded` | Toggle state (menus, accordions) |
| `aria-controls` | Relationship to controlled element |
| `aria-live` | Announce dynamic updates |
| `aria-current` | Current item (e.g., page) |
| `aria-required` | Required field |
| `aria-invalid` | Validation state |

```html
<button aria-expanded="false" aria-controls="menu">Menu</button>
<ul id="menu" hidden>…</ul>

<nav aria-label="Breadcrumb">
    <a href="/" aria-current="page">Home</a>
</nav>

<div aria-live="polite" role="status">Saved successfully</div>
```

### `aria-label` vs visible text
- Prefer visible text; `aria-label` overrides it for assistive tech.
- Keep the accessible name matching visible text (WCAG "label in name").

## Images, media, and forms
- `alt` on images (empty for decorative).
- Captions/transcripts for audio/video.
- Labels for all inputs.
- Error messages with `role="alert"` and `aria-describedby`.
- Don't convey meaning by color alone.

## Color & contrast
- Minimum contrast: **4.5:1** for normal text, **3:1** for large text (WCAG AA).
- Never rely on color alone (add icons/text/underline).
- Test with grayscale/color-blind simulators.

## Motion & preferences
```css
@media (prefers-reduced-motion: reduce) {
    * { animation: none !important; transition: none !important; }
}
```
- Respect `prefers-reduced-motion`.
- Avoid flashing content (seizure risk).
- Pause/stop moving content.

## Screen reader testing
- Test with VoiceOver (macOS), NVDA (Windows), or TalkBack (Android).
- Verify landmarks, headings, labels, and dynamic announcements.
- Check the accessibility tree in DevTools.

## Accessibility checklist
- [ ] `lang` set on `<html>`
- [ ] Descriptive `<title>`
- [ ] One `<h1>`, logical heading order
- [ ] Landmarks: header/nav/main/footer
- [ ] Skip link
- [ ] All images have appropriate `alt`
- [ ] All form controls labeled
- [ ] Keyboard operable; visible focus
- [ ] Color contrast ≥ 4.5:1
- [ ] Captions/transcripts
- [ ] ARIA used correctly (and sparingly)
- [ ] Page zoom to 200% works
- [ ] Announce dynamic changes (`aria-live`)

## Common Pitfalls
- "Div soup" with no semantics.
- `aria-hidden="true"` on focusable content.
- Clickable non-buttons.
- Removing focus outlines.
- Placeholder used as label.
- Redundant/wrong ARIA (`role="button"` on a `<button>`).
- Missing `alt` text.
- Low contrast text.

## Revision Points
1. Semantic elements describe meaning and create landmarks.
2. Use `header/nav/main/article/section/aside/footer` appropriately.
3. WCAG POUR: Perceivable, Operable, Understandable, Robust.
4. Native elements first; ARIA only when needed.
5. Keyboard + focus + labels + contrast are baseline.
6. Test with a screen reader and keyboard.

## Practice Exercises

1. **Basic — Landmark layout.** Create a page using `<header>`, `<nav>`, `<main>`, `<article>`, `<aside>`, and `<footer>` with one `h1` and ordered lower-level headings. Expected: landmarks form a clear outline that assistive tech can navigate by region/heading.
2. **Intermediate — Keyboard and ARIA basics.** Add a "Skip to content" link, a visible `:focus-visible` style, and a button that toggles a menu using `aria-expanded` and `aria-controls`. Expected: keyboard users can skip nav, see focus, and hear/see the expanded/collapsed state.
3. **Challenge — Accessible card section.** Build a small blog listing where each post is an `<article>` with a linked heading, an image with correct `alt`, and a `<time datetime="...">`; include an `aria-live="polite"` status area for "Saved" messages. Expected: screen readers announce structure/content correctly and dynamic status updates are announced without moving focus.
