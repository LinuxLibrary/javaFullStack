# 02 - Text, Lists, Links & Tables

## Overview
This note covers the everyday building blocks of content: headings and
paragraphs, text-level semantics, lists, hyperlinks, and tables. Getting these
right improves readability, accessibility, and SEO.

## Heading hierarchy
```html
<h1>Page title</h1>
<h2>Section</h2>
<h3>Subsection</h3>
<h4>Detail</h4>
<h5>Minor detail</h5>
<h6>Rarest</h6>
```
- Use **one `<h1>`** per page (the main topic).
- Do not skip levels (`h2` → `h4`) for styling reasons; use CSS to change size.
- Headings create a document outline used by screen readers and crawlers.

```mermaid
flowchart TD
    H1["h1 — Site/Page title"] --> H2a["h2 — Section A"]
    H1 --> H2b["h2 — Section B"]
    H2a --> H3a["h3 — Subsection"]
```

## Paragraphs & line breaks
```html
<p>A paragraph of text. Whitespace is
   collapsed   by the browser.</p>

<p>First line<br>Second line</p>

<hr> <!-- thematic break -->
```
- `<br>` is for meaningful line breaks (e.g., addresses, poetry), **not**
  spacing.
- `<hr>` represents a thematic break between sections.

## Text-level (inline) semantics
| Element | Meaning | Visual |
|---------|---------|--------|
| `<strong>` | Strong importance | bold |
| `<b>` | Bring attention (no importance) | bold |
| `<em>` | Stress emphasis | italic |
| `<i>` | Idiomatic text (terms, foreign words) | italic |
| `<mark>` | Highlighted/relevant text | yellow bg |
| `<small>` | Side comments, legal text | smaller |
| `<del>` | Deleted text | strikethrough |
| `<ins>` | Inserted text | underline |
| `<sub>` / `<sup>` | Subscript / superscript | H₂O, x² |
| `<u>` | Unarticulated annotation | underline |
| `<s>` | No-longer-accurate text | strikethrough |
| `<code>` | Inline code | mono |
| `<kbd>` | Keyboard input | mono |
| `<samp>` | Program output | mono |
| `<var>` | Variable | italic |
| `<abbr>` | Abbreviation | dotted underline |
| `<cite>` | Title of a work | italic |
| `<q>` | Inline quotation | quotes |
| `<time>` | Machine-readable date/time | none |
| `<dfn>` | Defining instance of a term | italic |

```html
<p>
    <strong>Warning:</strong> Save your work before <em>closing</em>.
    Water is <abbr title="Dihydrogen monoxide">H<sub>2</sub>O</abbr>.
    Press <kbd>Ctrl</kbd> + <kbd>S</kbd>.
    <mark>Important</mark>.
</p>

<p>Published on <time datetime="2026-12-12">12 December 2026</time>.</p>
```

### `strong` vs `b`, `em` vs `i`
- `<strong>` / `<em>` convey **semantic** meaning (importance/emphasis) to
  assistive tech and SEO.
- `<b>` / `<i>` are purely presentational conveniences. Prefer semantic tags.

## Block quotes
```html
<blockquote cite="https://example.com/source">
    <p>The best way to predict the future is to invent it.</p>
</blockquote>

<p>As Alan Kay said, <q>the best way to predict the future is to invent it</q>.</p>
```

## Preformatted text
```html
<pre><code>
public class Main {
    public static void main(String[] args) {
        System.out.println("Hello");
    }
}
</code></pre>
```
`<pre>` preserves whitespace and line breaks; `<code>` marks it as code.

## Lists

### Unordered list
```html
<ul>
    <li>Java</li>
    <li>Spring Boot
        <ul>
            <li>Web</li>
            <li>Data</li>
        </ul>
    </li>
    <li>React</li>
</ul>
```
Use for items where order does not matter. Only `<li>` may be a direct child.

### Ordered list
```html
<ol start="3" reversed>
    <li>Step three</li>
    <li value="10">Step ten</li>
    <li>Step eleven</li>
</ol>
```
Attributes: `start`, `reversed`, `type` (`1`, `a`, `A`, `i`, `I`).

### Description list
```html
<dl>
    <dt>HTML</dt>
    <dd>HyperText Markup Language</dd>

    <dt>CSS</dt>
    <dd>Cascading Style Sheets</dd>
</dl>
```
Use for term/definition, metadata, glossaries, FAQs.

### Lists comparison
```mermaid
flowchart LR
    Lists --> UL["ul — unordered"]
    Lists --> OL["ol — ordered"]
    Lists --> DL["dl — description"]
    UL --> LI["li items"]
    OL --> LI
    DL --> DT["dt term"]
    DL --> DD["dd description"]
```

## Hyperlinks (`<a>`)
Links are the "hyper" in HyperText.

```html
<a href="https://example.com">External site</a>
<a href="/about">Root-relative link</a>
<a href="../contact.html">Relative link</a>
<a href="#section-2">Jump to section</a>
<a href="report.pdf" download>Download PDF</a>
<a href="mailto:hello@example.com">Email us</a>
<a href="tel:+919876543210">Call us</a>
<a href="https://example.com" target="_blank" rel="noopener noreferrer">
    Open in new tab
</a>
```

### Link types
| Type | Example |
|------|---------|
| Absolute | `https://site.com/page` |
| Root-relative | `/products/list` |
| Relative | `../images/logo.png` |
| Fragment | `#pricing` |
| Protocol | `mailto:`, `tel:`, `sms:` |

### `target` and security
`target="_blank"` opens a new tab. Always add `rel="noopener noreferrer"` to
prevent **tabnabbing** (the new page accessing `window.opener`).

```html
<a href="https://untrusted.com" target="_blank" rel="noopener noreferrer">
    External
</a>
```

### Accessible link text
- Bad: `<a href="/x">Click here</a>`
- Good: `<a href="/x">Read the pricing guide</a>`
Screen-reader users often list links out of context; the text must stand alone.

### Skip link (accessibility)
```html
<a href="#main-content" class="skip-link">Skip to main content</a>
...
<main id="main-content">…</main>
```

### Anchor navigation
```html
<nav>
    <a href="#features">Features</a>
    <a href="#pricing">Pricing</a>
</nav>

<section id="features">…</section>
<section id="pricing">…</section>
```

## Tables
Tables present **tabular data** — rows and columns of related information. They
are **not** for page layout.

### Basic structure
```html
<table>
    <caption>Quarterly revenue (₹ lakh)</caption>
    <thead>
        <tr>
            <th scope="col">Quarter</th>
            <th scope="col">Revenue</th>
            <th scope="col">Growth</th>
        </tr>
    </thead>
    <tbody>
        <tr>
            <th scope="row">Q1</th>
            <td>120</td>
            <td>+8%</td>
        </tr>
        <tr>
            <th scope="row">Q2</th>
            <td>150</td>
            <td>+25%</td>
        </tr>
    </tbody>
    <tfoot>
        <tr>
            <th scope="row">Total</th>
            <td colspan="2">270</td>
        </tr>
    </tfoot>
</table>
```

### Table anatomy
```mermaid
flowchart TD
    Table["table"] --> Caption["caption"]
    Table --> Colgroup["colgroup / col"]
    Table --> Thead["thead"]
    Table --> Tbody["tbody"]
    Table --> Tfoot["tfoot"]
    Thead --> Row["tr"]
    Row --> TH["th (header cell)"]
    Row --> TD["td (data cell)"]
```

### Merging cells
```html
<tr>
    <td colspan="2">Spans two columns</td>
</tr>
<tr>
    <td rowspan="2">Spans two rows</td>
    <td>Cell</td>
</tr>
```

### Accessibility
- Use `<caption>` to describe the table.
- Use `<th scope="col">` / `scope="row"` to associate headers with cells.
- For complex tables use `headers` + `id` attributes.
- Never use tables for layout; use CSS Grid/Flexbox.

```html
<table>
    <tr>
        <th id="name">Name</th>
        <th id="price">Price</th>
    </tr>
    <tr>
        <td headers="name">Pen</td>
        <td headers="price">₹10</td>
    </tr>
</table>
```

## Common Pitfalls
- Multiple `<h1>`s or skipped heading levels.
- Using `<br>` for spacing instead of CSS.
- Using `<b>`/`<i>` when emphasis/importance is meant.
- "Click here" link text.
- `target="_blank"` without `rel="noopener"`.
- Tables used for layout.
- Missing `<caption>`/`scope` on data tables.
- Placing non-`<li>` elements directly inside `ul`/`ol`.

## Revision Points
1. One `h1`, no skipped heading levels.
2. Prefer `strong`/`em` over `b`/`i` for semantics.
3. `ul`/`ol` for lists, `dl` for term/definition.
4. Links: absolute vs relative vs fragment; use `rel="noopener"` with
   `target="_blank"`.
5. Link text must be descriptive.
6. Tables are for data only; use `caption`, `thead`, `th scope`.
7. `colspan`/`rowspan` merge cells.

## Practice Exercises

1. **Basic — Text and list markup.** Create a page with one `h1`, two `h2` sections, a paragraph using `<strong>` and `<em>`, an unordered list of 3 skills, and an ordered list of 3 learning steps. Expected: headings form a logical outline and lists render with bullets/numbers respectively.
2. **Intermediate — Links and a data table.** Add a nav with an internal `#contact` anchor, an external link using `target="_blank" rel="noopener noreferrer"`, and a table with `<caption>`, `<thead>`, two body rows, and `scope="col"/"row"`. Expected: links navigate correctly/safely and the table headers are associated with their cells.
3. **Challenge — Mini article page.** Build an article containing a blockquote with `cite`, a `<pre><code>` snippet, a description list for 3 terms, and a table using `colspan` in the footer row. Expected: all content renders with proper semantics (quote, code, definitions, merged table cell) and remains readable without CSS.
