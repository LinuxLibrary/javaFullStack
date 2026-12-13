# 05 - Cascade, Specificity & The Box Model

## Overview
The **cascade** decides *which* CSS declaration wins when several rules target
the same element. **Specificity** is the scoring system the cascade uses to
rank competing declarations. The **box model** defines how every element's
size is computed from content, padding, border, and margin. Together these
three concepts explain the vast majority of "why isn't my style applying?"
questions.

## Why it matters
- Understanding the cascade removes the temptation to sprinkle `!important`.
- Mastery of specificity lets you write override-friendly CSS architectures.
- The box model controls layout math — the #1 source of broken alignment and
  unexpected scrollbars.

---

## The cascade — order of precedence
When multiple declarations target the same property on the same element, the
browser resolves the conflict in this order (highest priority first):

```mermaid
flowchart TD
    A["1. Importance & origin<br/>user-agent < author < user + !important"] --> B["2. Specificity"]
    B --> C["3. Source order<br/>(later wins)"]
    C --> D["4. Inheritance<br/>(only if no declaration)"]
```

Expanded origin/importance priority (low → high):

| Priority | Origin / importance |
|----------|--------------------|
| 1 | User-agent (browser defaults) |
| 2 | User normal |
| 3 | Author (your CSS) normal |
| 4 | Author `!important` |
| 5 | User `!important` |
| 6 | User-agent `!important` |

The takeaway: **author `!important` beats normal author styles**, but a user
`!important` (accessibility override) still beats you. Inline styles live
between author-normal and author-`!important`.

### Inheritance
Some properties (color, font-family, line-height, text-align) inherit to
children automatically; others (margin, padding, border, width) do not. Use the
explicit keywords to control it:

```css
.child {
  color: inherit;      /* take parent's value */
  margin: initial;     /* reset to spec initial value */
  all: unset;          /* reset everything at once */
}
```

---

## Specificity
Specificity is a **tuple**, traditionally written `(a, b, c)`:

| Component | Counts | Example |
|-----------|--------|---------|
| `a` | ID selectors | `#header` |
| `b` | classes, attributes, pseudo-classes | `.btn`, `[type]`, `:hover` |
| `c` | elements, pseudo-elements | `div`, `::before` |

Inline styles beat any selector (think of them as a separate `(1,0,0,0)`
column). `!important` beats everything author-side.

### Comparing
Compare component by component, left to right — it is **not** base-10 math:

```css
#nav .link      /* (1,1,0) */
.nav .link      /* (0,2,0)  -> #nav wins because b-column ignored once a>0 */
ul li a         /* (0,0,3) */
a:hover::after  /* (0,1,2) */
```

### Visualized
```mermaid
flowchart LR
    ID["#id<br/>a = 100"] --> Class["class / :pseudo / [attr]<br/>b = 10"]
    Class --> Elem["element / ::pseudo<br/>c = 1"]
    Elem --> Win["Highest tuple wins"]
```

> Rule of thumb (not literal math): inline `1000` > id `100` > class `10` >
> element `1`. Useful for intuition, but compare columns for correctness.

### Managing specificity
- Prefer **classes** over IDs for styling; keep IDs for JS/anchors.
- Keep selectors shallow; avoid `div.main ul li a span`.
- Use **`:where()`** (zero specificity) for resets:
  ```css
  :where(ul, ol) { margin: 0; padding: 0; }
  ```
- **`:is()`** takes the specificity of its most specific argument.
- Adopt a naming convention (BEM) to keep specificity flat:
  ```css
  .card { }
  .card__title { }
  .card--featured { }
  ```

---

## The box model

```mermaid
flowchart TD
    subgraph Margin
        subgraph Border
            subgraph Padding
                Content["Content<br/>(width x height)"]
            end
        end
    end
    Margin --> Border --> Padding --> Content
```

### `content-box` vs `border-box`
By default `box-sizing: content-box`: `width` = content only, so padding and
border are **added** on top. `border-box` includes padding + border **inside**
the declared `width`/`height`.

```css
*, *::before, *::after {
  box-sizing: border-box;
}
```

```mermaid
flowchart LR
    subgraph content-box["content-box: width 200"]
        C1["content 200"] -.padding+border added.- S1["rendered 240"]
    end
    subgraph border-box["border-box: width 200"]
        C2["total stays 200"] -.includes padding/border.- S2["content shrinks"]
    end
```

| Property | Effect |
|----------|--------|
| `width`/`height` | content (content-box) or total (border-box) |
| `padding` | space inside the border, includes background |
| `border` | line around padding; `border-style` must not be `none` |
| `margin` | space outside border; never has background |
| `min-`/`max-width` | clamp the computed size |

### Shorthands and order
`padding`/`margin` shorthands follow **top right bottom left** (clockwise):
```css
padding: 8px 16px 8px 16px; /* T R B L */
padding: 8px 16px;          /* vertical | horizontal */
```

### Margin collapsing
Adjacent **vertical** margins collapse into the larger of the two (not summed).
This only happens in normal flow, between block boxes, and does **not** occur
with flex/grid items or floated/inline-block boxes.

```css
.a { margin-bottom: 30px; }
.b { margin-top: 20px; }   /* gap = 30px, not 50px */
```

### Overflow and box sizing
When content exceeds the box, `overflow` decides:
```css
.scroll { overflow: auto; }     /* scrollbars only if needed */
.hidden { overflow: hidden; }   /* clip, creates BFC */
```

### Percentage, `calc()`, and modern functions
```css
.half    { width: 50%; }                 /* of containing block */
.calc    { width: calc(100% - 2rem); }   /* mix units */
.clamp   { width: clamp(200px, 50%, 600px); }
.minmax  { width: max(200px, 40%); }
```

> Note: `padding-top`/`margin-top` percentages resolve against the **width**
> of the containing block, not the height — a classic gotcha.

---

## Common Pitfalls
- Reaching for `!important` instead of fixing specificity.
- Assuming specificity is base-10 (11 classes do **not** beat 1 ID).
- Forgetting `box-sizing: border-box`, causing widths to overflow.
- Not realizing `%` padding/margin is relative to **width**.
- Being surprised by margin collapsing between stacked sections.
- Styling with deep descendant selectors that are hard to override later.
- Using IDs for styling and then fighting their specificity.

## Revision Points
1. Cascade order: origin/importance → specificity → source order.
2. Specificity is `(id, class, element)` compared column-wise.
3. `:where()` = 0 specificity; `:is()` = most specific argument.
4. `border-box` puts padding + border inside the declared size.
5. Vertical margins collapse; `%` spacing resolves against width.
6. Prefer flat, class-based, shallow selectors.

## Practice Exercises

1. **Basic — Predict the winner.** Give `#nav .link` and `.nav .link` conflicting `color` declarations, then predict which applies before testing. Expected: `#nav .link` wins; compare as `(1,1,0)` vs `(0,2,0)`.
2. **Intermediate — Margin collapse.** Stack `.a { margin-bottom: 30px; }` and `.b { margin-top: 20px; }`. Expected: a 30px gap, not 50px; inside a flex container the margins no longer collapse.
3. **Challenge — Refactor specificity.** Replace a deep `!important` selector with BEM classes and a `:where()` reset, then override a rule. Expected: identical visuals with lower specificity and no `!important`.
