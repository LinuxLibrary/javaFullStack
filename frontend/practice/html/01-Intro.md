# 01 - HTML Fundamentals & Document Structure — Practice

Source: [01 - HTML Fundamentals & Document Structure](../../html/Notes/01-Intro.md)

## Practice Exercises

1. **Basic — Minimal valid page.** Create an HTML5 document with `<!DOCTYPE html>`, `<html lang="en">`, a `<head>` containing `charset`, `viewport`, and a `<title>`, and a `<body>` with one `<h1>` and one `<p>`. Expected: browser tab shows the title and the page renders the heading and paragraph without quirks-mode issues.
2. **Intermediate — Metadata and resource links.** Extend the page by adding a meta description, a favicon `<link>`, an external stylesheet `<link>`, and a `<script src="app.js" defer></script>` in the head. Expected: metadata is present in source, CSS loads, and the deferred script runs after parsing without blocking render.
3. **Challenge — Semantic skeleton with attributes.** Build a small "About Me" page using `<header>`, `<main>`, `<footer>`, an `id` on `<main>`, a reusable `class` on two paragraphs, and a `data-role="student"` attribute. Expected: a clean semantic DOM structure where global attributes can be selected/styled and data is readable via `dataset`.
