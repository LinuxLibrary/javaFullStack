# CSS Layout & Positioning

## Overview
This note explores how CSS controls layout using the box model, display modes, floating, and modern layout systems like Flexbox.

## Box Model
Every element is a rectangular box comprising:
- `content`: the element's content.
- `padding`: space between content and border.
- `border`: the outline around the element.
- `margin`: space outside the border.

## Display Types
- `display: block`: element takes full width and starts on a new line.
- `display: inline`: element flows inline with text.
- `display: inline-block`: inline but can have width/height.
- `display: none`: element is removed from layout.

## Positioning
- `static` (default)
- `relative` (position relative to normal location)
- `absolute` (position relative to nearest positioned ancestor)
- `fixed` (position relative to viewport)

## Float (Legacy Layout)
Floating elements (`float: left/right`) allow other content to wrap around them. Common for text-wrapping and image placement.

## Flexbox (Modern Layout)
`display: flex` creates a flex container for flexible row/column layouts.
- `justify-content`: horizontal alignment
- `align-items`: vertical alignment

## Backgrounds
- `background-color`: solid color.
- `background-image`: images as backgrounds.

## Common Pitfalls
- Using floats for layout can break when content height changes (use flexbox or grid instead).
- `position: absolute` removes elements from document flow; be sure to set proper offsets.
- Forgetting `box-sizing: border-box` can make padding/borders inflate sizes.

## Code Example

```html
<div class="layout">
  <div class="box">Box A</div>
  <div class="box highlight">Box B (relative)</div>
</div>
```

```css
.layout { display: flex; gap: 12px; }
.box { width: 120px; padding: 16px; border: 2px solid #333; margin: 8px; background: #eef; }
.highlight { position: relative; top: 10px; background: #cde; }
```

## Example files
- [code/box.html](../code/box.html) + [code/box.css](../code/box.css) (box model examples)
- [code/float.html](../code/float.html) + [code/float.css](../code/float.css) (float layout)
- [code/c1_567-flex.html](../code/c1_567-flex.html) + [code/flex.css](../code/flex.css) (flexbox layout)
- [code/c18-bgVideo.html](../code/c18-bgVideo.html) (background video example)

## Practice Exercises

1. **Basic — Box model math.** For `width: 200px; padding: 16px; border: 2px`, compute the rendered width under `content-box` and `border-box`. Expected: `236px` vs `200px`.
2. **Intermediate — Corner badge.** With a `position: relative` parent, place a badge using `position: absolute; top: 0; right: 0`. Expected: the badge is pinned to the parent's top-right corner.
3. **Challenge — Responsive card row.** Build three cards in a flex container with `gap` and `flex-wrap: wrap`, then shrink the viewport. Expected: one row on desktop that wraps into multiple rows when narrow.
