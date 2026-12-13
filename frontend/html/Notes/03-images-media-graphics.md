# 03 - Images, Media & Graphics

## Overview
Modern pages are visual. HTML provides elements for images (`<img>`), responsive
image sets (`srcset`/`<picture>`), audio, video, embedded documents (`<iframe>`),
and vector/raster graphics (`<svg>`, `<canvas>`). Used well, media is accessible
and fast; used poorly, it bloats pages and breaks assistive technology.

## The `<img>` element
```html
<img src="images/pen.png"
     alt="A blue ballpoint pen on a white background"
     width="400"
     height="300"
     loading="lazy">
```

| Attribute | Purpose |
|-----------|---------|
| `src` | Image URL (required) |
| `alt` | Text alternative (required for content images) |
| `width`/`height` | Intrinsic size → prevents layout shift |
| `loading="lazy"` | Defer offscreen images |
| `decoding="async"` | Hint for decoding off main thread |
| `srcset`/`sizes` | Responsive candidates |
| `usemap` | Client-side image map |

### Why `width` and `height` are important
Browsers reserve space based on the aspect ratio derived from these attributes,
preventing **Cumulative Layout Shift (CLS)**. CSS can still resize the image.

## `alt` text — accessibility rules
```html
<!-- Informative image: describe the content/purpose -->
<img src="chart.png" alt="Sales grew 25% from Q1 to Q2">

<!-- Decorative image: empty alt, so screen readers skip it -->
<img src="divider.png" alt="">

<!-- Functional image inside a link/button: describe the action -->
<a href="/cart"><img src="cart.svg" alt="View cart"></a>

<!-- Image with a caption: alt can be short; caption gives context -->
<figure>
    <img src="bridge.jpg" alt="Golden Gate Bridge at sunset">
    <figcaption>The Golden Gate Bridge, San Francisco.</figcaption>
</figure>
```
- Never omit `alt` (it may make screen readers read the filename).
- Never write "image of…" — screen readers already announce "image".
- Purely decorative → `alt=""` and `role="presentation"` (optional).

## Responsive images: `srcset` + `sizes`
Serve the best image for the device's width/pixel density.
```html
<img
    src="pen-800.jpg"
    srcset="pen-400.jpg 400w,
            pen-800.jpg 800w,
            pen-1600.jpg 1600w"
    sizes="(max-width: 600px) 100vw,
           (max-width: 1200px) 50vw,
           33vw"
    alt="A blue pen">
```
- `w` descriptors = intrinsic widths.
- `sizes` tells the browser the displayed width at each breakpoint.
- The browser picks the smallest sufficient candidate.

### Density descriptors (for fixed-size images)
```html
<img src="logo.png"
     srcset="logo.png 1x, logo@2x.png 2x"
     alt="Logo" width="120" height="40">
```

## `<picture>` — art direction & formats
Choose different images or formats per condition.
```html
<picture>
    <source media="(min-width: 1000px)" srcset="hero-wide.avif" type="image/avif">
    <source media="(min-width: 1000px)" srcset="hero-wide.webp" type="image/webp">
    <source srcset="hero-narrow.avif" type="image/avif">
    <img src="hero-narrow.jpg" alt="Team collaborating">
</picture>
```
Browser picks the **first matching** `<source>`; `<img>` is the fallback.

```mermaid
flowchart TD
    Picture["<picture>"] --> S1["source (wide AVIF)"]
    Picture --> S2["source (wide WebP)"]
    Picture --> S3["source (narrow AVIF)"]
    Picture --> IMG["img fallback JPG"]
    S1 -->|first match wins| Pick["Rendered image"]
    S2 --> Pick
    S3 --> Pick
    IMG --> Pick
```

### Common image formats
| Format | Best for | Transparency | Animation |
|--------|----------|--------------|-----------|
| JPEG | Photos | No | No |
| PNG | Graphics, transparency | Yes | No |
| GIF | Simple animation | 1-bit | Yes |
| WebP | Photos + graphics (modern) | Yes | Yes |
| AVIF | Best compression (modern) | Yes | Yes |
| SVG | Icons, logos, vectors | Yes | Yes |

## `<figure>` and `<figcaption>`
Self-contained media/content with an optional caption.
```html
<figure>
    <img src="architecture.png" alt="Three-tier web architecture">
    <figcaption>Figure 1 — A typical three-tier architecture.</figcaption>
</figure>
```

## Audio
```html
<audio controls preload="metadata">
    <source src="podcast.ogg" type="audio/ogg">
    <source src="podcast.mp3" type="audio/mpeg">
    Your browser does not support the audio element.
</audio>
```
| Attribute | Purpose |
|-----------|---------|
| `controls` | Show play/pause UI |
| `autoplay` | Start automatically (often blocked) |
| `muted` | Required for reliable autoplay |
| `loop` | Repeat |
| `preload` | `none` / `metadata` / `auto` |

⚠️ Autoplaying audio is hostile UX and often blocked by browsers.

## Video
```html
<video controls width="640" height="360" poster="thumb.jpg" preload="metadata">
    <source src="demo.webm" type="video/webm">
    <source src="demo.mp4" type="video/mp4">
    <track kind="captions" src="demo.en.vtt" srclang="en" label="English" default>
    Your browser does not support the video element.
</video>
```

### `video` attributes
| Attribute | Purpose |
|-----------|---------|
| `controls` | Native controls |
| `poster` | Preview image before play |
| `autoplay` / `muted` | Autoplay (muted required) |
| `loop` | Loop |
| `playsinline` | Avoid fullscreen on iOS |
| `preload` | Loading hint |

### Captions & transcripts (`<track>`)
Accessibility requires captions for audio content. Provide a WebVTT file
(`.vtt`):
```vtt
WEBVTT

00:00:01.000 --> 00:00:04.000
Welcome to the Java Full Stack course.
```

## `<iframe>` — embedded documents
```html
<iframe
    src="https://www.youtube.com/embed/VIDEO_ID"
    title="Course intro video"
    width="560" height="315"
    loading="lazy"
    allowfullscreen
    referrerpolicy="no-referrer">
</iframe>
```
- Always include a descriptive `title` (used by screen readers).
- Use `loading="lazy"` for offscreen embeds.
- Restrict with `sandbox` when embedding untrusted content:
```html
<iframe src="https://untrusted.example" sandbox="allow-scripts"></iframe>
```
- `<iframe>` content is a separate browsing context (its own DOM).

## SVG — scalable vector graphics
Inline SVG can be styled with CSS and is crisp at any size.
```html
<svg width="24" height="24" viewBox="0 0 24 24" role="img"
     aria-label="Shopping cart">
    <path d="M7 18a2 2 0 1 0 0 4 2 2 0 0 0 0-4zm10 0a2 2 0 1 0 0 4 2 2 0 0 0 0-4zM7.2 14h9.5l1.8-8H5.2l2 8z"/>
</svg>
```
- Great for icons, logos, charts, diagrams.
- Add `role="img"` + `aria-label` or a `<title>` child for accessibility.
- Can be embedded inline or via `<img src="icon.svg">` (then not CSS-styleable).

## `<canvas>` — pixel drawing via JavaScript
```html
<canvas id="chart" width="400" height="200">
    Your browser does not support canvas.
</canvas>
<script>
    const ctx = document.getElementById('chart').getContext('2d');
    ctx.fillStyle = '#6d28d9';
    ctx.fillRect(20, 20, 120, 80);
</script>
```
- Raster drawing: good for games, charts, image editing.
- No built-in accessibility → provide fallback text and ARIA.
- Prefer SVG for static graphics; canvas for dynamic/pixel-heavy rendering.

## SVG vs Canvas
| Aspect | SVG | Canvas |
|--------|-----|--------|
| Type | Vector | Raster (pixels) |
| DOM | Each shape is an element | Single bitmap |
| CSS styling | Yes | No (draw via JS) |
| Accessibility | Good | Poor |
| Performance | Better for few elements | Better for many/sprites |

## Image best practices
- Compress images; serve modern formats (WebP/AVIF) with fallbacks.
- Set `width`/`height` to avoid layout shift.
- Use `loading="lazy"` below the fold; eager for hero images.
- Provide `alt` for every informative image.
- Use CDNs and cache headers.
- Use `fetchpriority="high"` for the LCP hero image.

## Common Pitfalls
- Missing/empty `alt` semantics (decorative vs informative).
- Serving huge images scaled down with CSS.
- Forgetting `width`/`height` → layout shift.
- Autoplaying video/audio with sound.
- Embedding untrusted iframes without `sandbox`.
- Using canvas for content that needs accessibility.
- Assuming every browser supports AVIF/WebP (provide fallbacks).

## Revision Points
1. `<img>` needs `src` + `alt`; set intrinsic dimensions.
2. `srcset`/`sizes` and `<picture>` make images responsive.
3. `<figure>`/`<figcaption>` pair media with captions.
4. `<video>`/`<audio>` need `controls` and captions/tracks.
5. `<iframe>`: title + lazy + sandbox.
6. SVG for scalable graphics; Canvas for dynamic pixel drawing.
7. Optimize formats, sizes, and loading for performance.

## Practice Exercises

1. **Basic — Accessible image with caption.** Insert an image using `src`, meaningful `alt`, `width`, `height`, and wrap it in a `<figure>` with a `<figcaption>`. Expected: image reserves space (no layout shift), shows caption, and screen readers announce the alt/caption.
2. **Intermediate — Responsive picture and video.** Use a `<picture>` with an AVIF/WebP source and JPG `<img>` fallback, then embed a `<video controls preload="metadata" poster="...">` with two sources and a captions `<track>`. Expected: browser picks a supported image format and video plays with controls/captions available.
3. **Challenge — Media + graphics card.** Build a "Course intro" section containing a lazy-loaded YouTube `<iframe>` (with `title`), an inline SVG icon with `role="img"`/`aria-label`, and a `<canvas>` with fallback text. Expected: embed loads safely, SVG scales crisply, and canvas shows a drawn shape or fallback text.
