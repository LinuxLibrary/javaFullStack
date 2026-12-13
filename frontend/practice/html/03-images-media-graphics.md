# 03 - Images, Media & Graphics — Practice

Source: [03 - Images, Media & Graphics](../../html/Notes/03-images-media-graphics.md)

## Practice Exercises

1. **Basic — Accessible image with caption.** Insert an image using `src`, meaningful `alt`, `width`, `height`, and wrap it in a `<figure>` with a `<figcaption>`. Expected: image reserves space (no layout shift), shows caption, and screen readers announce the alt/caption.
2. **Intermediate — Responsive picture and video.** Use a `<picture>` with an AVIF/WebP source and JPG `<img>` fallback, then embed a `<video controls preload="metadata" poster="...">` with two sources and a captions `<track>`. Expected: browser picks a supported image format and video plays with controls/captions available.
3. **Challenge — Media + graphics card.** Build a "Course intro" section containing a lazy-loaded YouTube `<iframe>` (with `title`), an inline SVG icon with `role="img"`/`aria-label`, and a `<canvas>` with fallback text. Expected: embed loads safely, SVG scales crisply, and canvas shows a drawn shape or fallback text.
