# 02 - HTML Elements, Forms & HTML5

## Overview
HTML describes the structure and meaning of web content using **elements**
(tags) with attributes. HTML5 added semantic elements, native form validation,
multimedia, and richer input types.

## Document skeleton
```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Shop</title>
    <link rel="stylesheet" href="styles.css">
</head>
<body>
    <!-- content -->
    <script src="app.js" defer></script>
</body>
</html>
```

## Diagram — DOM tree
```mermaid
flowchart TD
    html --> head
    html --> body
    head --> title
    head --> meta
    body --> header
    body --> main
    body --> footer
    main --> section
    section --> h1
    section --> p
```

## Common elements
| Element | Purpose |
|---------|---------|
| `h1`–`h6` | Headings |
| `p` | Paragraph |
| `a` | Link |
| `img` | Image |
| `ul`/`ol`/`li` | Lists |
| `table`/`tr`/`td` | Tables |
| `div`/`span` | Generic block/inline containers |
| `header`/`nav`/`main`/`section`/`article`/`aside`/`footer` | Semantic layout |

## Text & inline
```html
<h1>Product</h1>
<p>A <strong>great</strong> product with <em>style</em>.</p>
<a href="/products" title="View all">Products</a>
<img src="pen.png" alt="Blue pen" width="200">
```

## Forms
```html
<form action="/api/products" method="post">
    <label for="name">Name</label>
    <input id="name" name="name" type="text" required maxlength="100">

    <label for="price">Price</label>
    <input id="price" name="price" type="number"
           min="0" step="0.01" required>

    <label for="email">Email</label>
    <input id="email" name="email" type="email" required>

    <label for="image">Image</label>
    <input id="image" name="image" type="file" accept="image/*">

    <select name="category">
        <option value="pen">Pen</option>
        <option value="book">Book</option>
    </select>

    <textarea name="description" rows="4"></textarea>

    <button type="submit">Save</button>
</form>
```

## HTML5 input types
| Type | Use |
|------|-----|
| `email` | Email validation |
| `number` | Numeric with min/max/step |
| `date`/`time`/`datetime-local` | Date pickers |
| `range` | Slider |
| `color` | Color picker |
| `url` | URL validation |
| `tel` | Phone (pattern) |
| `search` | Search field |
| `file` | Upload |

## Validation attributes
```html
<input required minlength="3" maxlength="20" pattern="[A-Za-z]+">
<input type="number" min="1" max="100">
<input type="email" required>
```
Client-side validation improves UX but **server-side validation is mandatory**.

## Semantic HTML
```mermaid
flowchart TD
    Body --> Header["header (logo/nav)"]
    Body --> Nav["nav (links)"]
    Body --> Main["main (content)"]
    Body --> Aside["aside (related)"]
    Body --> Footer["footer"]
    Main --> Article["article (self-contained)"]
    Main --> Section["section (thematic)"]
```
Benefits: accessibility, SEO, readability, maintainability.

## Accessibility (a11y) basics
- Use semantic elements (`button`, `nav`, `main`).
- `alt` text on images (empty `alt=""` for decorative).
- Labels tied to inputs (`for`/`id`).
- Keyboard navigation and visible focus.
- Sufficient color contrast.
- ARIA only when native semantics are insufficient:
```html
<button aria-label="Close dialog">×</button>
```

## Tables
```html
<table>
    <thead>
        <tr><th>Name</th><th>Price</th></tr>
    </thead>
    <tbody>
        <tr><td>Pen</td><td>$2</td></tr>
    </tbody>
    <caption>Product list</caption>
</table>
```

## Media
```html
<video src="demo.mp4" controls width="400"></video>
<audio src="song.mp3" controls></audio>
<iframe src="https://example.com" title="Embedded"></iframe>
```

## Common Pitfalls
- Using `div` for everything (loses semantics/accessibility).
- Missing `alt` text.
- Skipping heading levels (`h1` → `h4`).
- Relying on client-side validation only.
- Not setting `charset`/`viewport`.

## Revision Points
1. HTML = structure + semantics.
2. Forms + HTML5 input types + validation.
3. Semantic elements improve a11y and SEO.
4. Always validate on the server too.
5. `alt`, labels, and keyboard access are baseline a11y.
