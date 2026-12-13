# 01 - HTML Fundamentals & Document Structure

## Overview
HTML (**HyperText Markup Language**) is the standard markup language for
describing the **structure and meaning** of web content. It is not a programming
language: it has no variables, loops, or logic. Instead it uses **elements**
(tags) to annotate pieces of content so the browser knows what each piece *is* —
a heading, a paragraph, a link, a form field, an image.

HTML provides the *skeleton*; CSS provides *presentation*; JavaScript provides
*behavior*.

## Why it matters
- Every web page, SPA, and server-rendered view ultimately renders HTML.
- Correct structure is the foundation of accessibility (screen readers),
  SEO (search engines), and maintainability.
- Semantic HTML communicates intent, not just appearance.
- Understanding the parsing model (the DOM) is required to use CSS and JS
  effectively.

## The three pillars of the web
```mermaid
flowchart LR
    HTML["HTML<br/>Structure & meaning"] --> Page["Rendered Page"]
    CSS["CSS<br/>Presentation & layout"] --> Page
    JS["JavaScript<br/>Behavior & interactivity"] --> Page
```

## A complete HTML document
```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="A demo page about HTML fundamentals">
    <title>HTML Fundamentals</title>
    <link rel="stylesheet" href="styles.css">
    <link rel="icon" href="favicon.ico">
    <script src="app.js" defer></script>
</head>
<body>
    <header>
        <h1>HTML Fundamentals</h1>
    </header>
    <main>
        <p>This is the page content.</p>
    </main>
    <footer>
        <p>&copy; 2026</p>
    </footer>
</body>
</html>
```

## Anatomy of an element
```mermaid
flowchart LR
    Open["Opening tag<br/>&lt;p class=\"intro\"&gt;"] --> Content["Content<br/>Hello world"]
    Content --> Close["Closing tag<br/>&lt;/p&gt;"]
    Open --> Attr["Attributes<br/>class=\"intro\""]
```

| Part | Example | Purpose |
|------|---------|---------|
| Element | `<p>...</p>` | A unit of content |
| Opening tag | `<p>` | Starts the element |
| Closing tag | `</p>` | Ends the element |
| Attribute | `class="intro"` | Extra info (name=value) |
| Content | `Hello` | Text or child elements |
| Void element | `<img>` | No closing tag |

### Void (self-closing) elements
Some elements cannot have children and have no closing tag:

```html
<img src="logo.png" alt="Logo">
<br>
<hr>
<input type="text">
<meta charset="UTF-8">
<link rel="stylesheet" href="style.css">
```

## The `<!DOCTYPE html>` declaration
- Must be the **very first line**.
- Tells the browser to use **standards mode** (not quirks mode).
- It is not a tag and has no closing tag.
- `<!DOCTYPE html>` = HTML5.

Without a doctype, browsers fall back to "quirks mode", which changes box-model
and layout behavior and causes inconsistent rendering.

## The `<html>` root element
```html
<html lang="en" dir="ltr">
```
- The root of every document.
- `lang` declares the page language → helps screen readers, spell-check, and
  search engines.
- `dir` sets text direction (`ltr` / `rtl`) for internationalization.

## The `<head>` — metadata (not visible)
The head contains machine-readable information about the document.

| Element | Purpose |
|---------|---------|
| `<title>` | Browser tab / search result title (required) |
| `<meta charset>` | Character encoding (always UTF-8) |
| `<meta name="viewport">` | Mobile scaling |
| `<meta name="description">` | SEO snippet |
| `<meta name="author">` | Author info |
| `<link rel="stylesheet">` | External CSS |
| `<link rel="icon">` | Favicon |
| `<script defer>` | JavaScript |
| `<style>` | Embedded CSS |
| `<base>` | Base URL for relative links |

```html
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Learn HTML from scratch">
    <meta name="theme-color" content="#6d28d9">
    <title>Learn HTML — Java Full Stack Notes</title>
</head>
```

### Why `charset` comes first
The browser must know the encoding **before** reading the rest of the document.
If `UTF-8` is missing, accented characters and emoji can render as `Ã©` mojibake.

### Why `viewport` matters
```html
<meta name="viewport" content="width=device-width, initial-scale=1.0">
```
Without it, mobile browsers assume a ~980px-wide page and zoom out, making text
tiny. This tag makes the layout width match the device width.

## The `<body>` — visible content
Everything the user sees and interacts with lives inside `<body>`: text, images,
links, forms, media, and the elements that CSS styles and JS manipulates.

## Element categories: block vs inline
```mermaid
flowchart TD
    Elements[Elements] --> Block["Block-level<br/>starts on a new line<br/>takes full width"]
    Elements --> Inline["Inline<br/>flows within text<br/>takes content width"]
    Block --> BlockEx["div, p, h1-h6, section, ul, li, header, footer, form"]
    Inline --> InlineEx["span, a, strong, em, img, code, label, input"]
```

- **Block** elements stack vertically and can contain block or inline content.
- **Inline** elements sit inside text and (mostly) may not contain block elements.
- CSS `display` can change this (`display: block | inline | inline-block | flex | grid | none`).

## Global attributes
These apply to (almost) all elements.

| Attribute | Purpose |
|-----------|---------|
| `id` | Unique identifier (one per page) |
| `class` | One or more space-separated class names |
| `style` | Inline CSS |
| `title` | Tooltip / extra info |
| `lang` | Language of the element's content |
| `dir` | Text direction |
| `hidden` | Hide element |
| `tabindex` | Keyboard focus order |
| `contenteditable` | Make content editable |
| `data-*` | Custom data attributes |
| `role` | ARIA role |
| `aria-*` | ARIA accessibility states |
| `draggable` | Enable drag-and-drop |

```html
<div id="product-42" class="card featured" data-price="19.99"
     title="Product card" lang="en">
    ...
</div>
```

### `id` vs `class`
| `id` | `class` |
|------|---------|
| Unique per document | Reusable on many elements |
| High CSS specificity | Lower specificity |
| Used for anchors (`#id`) | Used for styling groups |
| `document.getElementById` | `querySelectorAll('.class')` |

## Comments
```html
<!-- This is a comment; not rendered -->
```
Use for explaining non-obvious markup. Do not leave secrets in comments.

## Character entities / escapes
Some characters are reserved or cannot be typed directly.

| Entity | Renders |
|--------|---------|
| `&lt;` | `<` |
| `&gt;` | `>` |
| `&amp;` | `&` |
| `&quot;` | `"` |
| `&apos;` | `'` |
| `&nbsp;` | non-breaking space |
| `&copy;` | © |
| `&mdash;` | — |
| `&#8377;` | ₹ |

```html
<p>Use &lt;div&gt; to create a block &amp; &lt;span&gt; for inline.</p>
```

## Whitespace collapsing
HTML collapses sequences of whitespace (spaces, tabs, newlines) into a single
space. To preserve formatting use `<pre>`:
```html
<pre>
Line 1
    indented line 2
</pre>
```

## Nested structure rules
- Elements must nest properly: `<p><strong>text</strong></p>` ✅
- Overlapping is invalid: `<p><strong>text</p></strong>` ❌
- The browser will "fix" bad markup, but never rely on it.

## How the browser builds the page (Parsing → DOM)
```mermaid
flowchart LR
    Bytes["HTML bytes"] --> Decode["Decode using charset"]
    Decode --> Tokens["Tokenize → tags/text"]
    Tokens --> Tree["Build DOM tree"]
    Tree --> CSSOM["Parse CSS → CSSOM"]
    CSSOM --> Render["Render tree"]
    Tree --> Render
    Render --> Layout["Layout (reflow)"]
    Layout --> Paint["Paint (pixels)"]
```

1. **Download** HTML.
2. **Parse** into tokens and build the **DOM** (Document Object Model).
3. Fetch and parse CSS into the **CSSOM**.
4. Combine DOM + CSSOM into a **render tree**.
5. **Layout** computes geometry; **paint** draws pixels.
6. JavaScript can read/modify the DOM and trigger re-layout/re-paint.

## DOM preview
The HTML above becomes a tree:
```mermaid
flowchart TD
    document --> html
    html --> head
    html --> body
    head --> meta
    head --> title
    body --> header
    body --> main
    body --> footer
    main --> p
```

## Script loading: `defer` vs `async`
```mermaid
flowchart LR
    subgraph defer
        D1["Parse HTML"] --> D2["Download JS in parallel"]
        D2 --> D3["Execute after parsing, in order"]
    end
    subgraph async
        A1["Parse HTML"] --> A2["Download JS in parallel"]
        A2 --> A3["Execute immediately when ready"]
    end
```

| Attribute | Behavior |
|-----------|----------|
| (none) | Blocks parsing until downloaded+executed |
| `defer` | Downloads in parallel, executes after parse, preserves order |
| `async` | Downloads in parallel, executes ASAP, order not guaranteed |

Use `defer` for app scripts; `async` for independent analytics.

## Well-formedness & validation
- Validate with the W3C Nu HTML Checker.
- Common issues: duplicate `id`, unclosed tags, block inside inline, missing
  `alt`, missing `lang`, invalid nesting.

## Common Pitfalls
- Omitting `<!DOCTYPE html>` → quirks mode.
- Missing `charset` → broken characters.
- Missing viewport meta → broken mobile scaling.
- Duplicate `id` values.
- Using `<br>` to create spacing instead of CSS margins.
- Using tables or `div`s for layout instead of semantic elements + CSS.
- Block elements inside inline elements.
- Leaving `alt` off images.

## Revision Points
1. HTML = structure/meaning; CSS = style; JS = behavior.
2. `<!DOCTYPE html>` must be first; standards mode.
3. Head = metadata; body = visible content.
4. `lang`, `charset`, and `viewport` are essential.
5. Block vs inline vs void elements.
6. Global attributes: `id`, `class`, `style`, `data-*`, `aria-*`.
7. The DOM is the browser's tree representation of the parsed HTML.
8. `defer`/`async` control script loading.

## Practice Exercises

1. **Basic — Minimal valid page.** Create an HTML5 document with `<!DOCTYPE html>`, `<html lang="en">`, a `<head>` containing `charset`, `viewport`, and a `<title>`, and a `<body>` with one `<h1>` and one `<p>`. Expected: browser tab shows the title and the page renders the heading and paragraph without quirks-mode issues.
2. **Intermediate — Metadata and resource links.** Extend the page by adding a meta description, a favicon `<link>`, an external stylesheet `<link>`, and a `<script src="app.js" defer></script>` in the head. Expected: metadata is present in source, CSS loads, and the deferred script runs after parsing without blocking render.
3. **Challenge — Semantic skeleton with attributes.** Build a small "About Me" page using `<header>`, `<main>`, `<footer>`, an `id` on `<main>`, a reusable `class` on two paragraphs, and a `data-role="student"` attribute. Expected: a clean semantic DOM structure where global attributes can be selected/styled and data is readable via `dataset`.
