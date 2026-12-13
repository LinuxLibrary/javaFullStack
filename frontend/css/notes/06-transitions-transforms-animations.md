# 06 - Transitions, Transforms & Animations

## Overview
Motion in CSS comes from three related features: **transitions** (animate
between two states on a property change), **transforms** (move/rotate/scale an
element in 2D or 3D), and **animations** (keyframed sequences that can loop,
pause, and run without a state change). Used well, motion clarifies feedback
and hierarchy; used poorly, it distracts and harms accessibility.

## Why it matters
- Micro-interactions (hover, focus) make UIs feel responsive.
- Transforms are GPU-accelerated and cheap compared to animating layout.
- Animations communicate state changes without extra markup or JS.

---

## Transitions
A transition interpolates a property from its old value to a new value when
that value changes (e.g. on `:hover`).

```css
.button {
  background: #2563eb;
  transition: background-color 200ms ease, transform 200ms ease;
}
.button:hover {
  background: #1d4ed8;
  transform: translateY(-2px);
}
```

### The four longhands
| Property | Meaning | Example |
|----------|---------|---------|
| `transition-property` | which props animate | `background-color, transform` |
| `transition-duration` | how long | `200ms` |
| `transition-timing-function` | easing curve | `ease`, `cubic-bezier(...)` |
| `transition-delay` | wait before starting | `0ms` |

### Timing functions
```mermaid
flowchart LR
    Linear["linear"] --> Ease["ease / ease-in / ease-out / ease-in-out"]
    Ease --> Custom["cubic-bezier(.2,.8,.2,1)"]
    Custom --> Steps["steps(4, end)"]
```

```css
transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
```

### What can be transitioned
Only properties with **interpolatable** values: colors, lengths, opacity,
transform, etc. `display`, `visibility`, and `height: auto` are not
interpolatable in the classic model — though modern browsers support
`transition-behavior: allow-discrete` and `interpolate-size: allow-keywords`.

### Best practice
- Avoid `transition: all` — it can animate unexpected properties; be explicit.
- Animate **`transform` and `opacity`** for 60fps; avoid `width`, `height`,
  `top`, `left` (they trigger layout).

---

## Transforms
`transform` repositions/reshapes an element **without affecting layout** of
siblings (it does not reflow).

```css
.card        { transform: translate(10px, 0) rotate(2deg) scale(1.05); }
.card--flip  { transform: rotateY(180deg); }
```

### Functions
| Function | Effect |
|----------|--------|
| `translate(x, y)` | move (also `translate3d`) |
| `scale(sx, sy)` | resize |
| `rotate(angle)` | rotate (2D) / `rotateX/Y/Z` (3D) |
| `skew(ax, ay)` | slant |
| `matrix(...)` | combined 2D matrix |

### The crucial gotchas
- **Order matters.** `translate(...) rotate(...)` ≠ `rotate(...) translate(...)`.
- `transform-origin` sets the pivot (default center).
- A transformed element creates a **containing block** for `position: fixed`
  and `position: absolute` descendants — a common bug source.
- `translate` percentages are relative to the element's **own** size:
  ```css
  .center { position: absolute; top: 50%; left: 50%;
            transform: translate(-50%, -50%); }
  ```

### 3D and perspective
```css
.scene  { perspective: 800px; }
.card-3d { transform: rotateY(15deg); transform-style: preserve-3d; }
```

### Visualizing a transform chain
```mermaid
flowchart LR
    Original --> Translate["translate(20px)"] --> Rotate["rotate(10deg)"] --> Scaled["scale(1.1)"] --> Final
```

---

## Keyframe animations
`@keyframes` defines named steps; `animation` applies them. Unlike
transitions, animations run by themselves and support loops, direction, and
multiple stops.

```css
@keyframes pulse {
  0%   { transform: scale(1);    opacity: 1; }
  50%  { transform: scale(1.08); opacity: 0.85; }
  100% { transform: scale(1);    opacity: 1; }
}

.badge {
  animation: pulse 1.5s ease-in-out infinite;
}
```

### Animation longhands / shorthand
```css
animation-name: pulse;
animation-duration: 1.5s;
animation-timing-function: ease-in-out;
animation-delay: 0s;
animation-iteration-count: infinite;   /* or a number */
animation-direction: normal;           /* alternate | reverse */
animation-fill-mode: both;             /* forwards/backwards */
animation-play-state: running;         /* paused */
```

| Fill mode | Effect |
|-----------|--------|
| `none` | no styles applied outside duration |
| `forwards` | keep last keyframe after finishing |
| `backwards` | apply first keyframe during delay |
| `both` | both of the above |

```mermaid
stateDiagram-v2
    [*] --> Running
    Running --> Paused: animation-play-state: paused
    Paused --> Running: running
    Running --> Finished: iteration complete
    Finished --> [*]
```

### Benefits vs transitions
- Loop, multi-step, direction control, and independent playback.
- Can animate from nothing (no prior state required).
- Can be paused/resumed via `animation-play-state` or JS.

---

## Performance & the compositor
```mermaid
flowchart LR
    Layout["Layout / Reflow<br/>width, top, margin"] --> Paint["Paint<br/>background, color"]
    Paint --> Composite["Composite<br/>transform, opacity"]
    Composite --> GPU["GPU (fast)"]
```

- **Layout** → **Paint** → **Composite** is the render pipeline.
- `transform`, `opacity`, and `filter` can skip layout/paint and run on the
  compositor (GPU) — these animate at 60fps.
- `will-change: transform` hints the browser to promote a layer, but overuse
  wastes memory — apply sparingly and remove when done.

---

## Accessibility
```css
@media (prefers-reduced-motion: reduce) {
  *, *::before, *::after {
    animation-duration: 0.001ms !important;
    animation-iteration-count: 1 !important;
    transition-duration: 0.001ms !important;
    scroll-behavior: auto !important;
  }
}
```

- Respect `prefers-reduced-motion` for vestibular-sensitive users.
- Never rely solely on motion to convey meaning.
- Avoid flashing content (seizure risk); keep flashes ≤ 3 per second.

---

## Common Pitfalls
- `transition: all` animating unintended properties.
- Animating `width`/`height`/`top`/`left` instead of `transform` (jank).
- Expecting `height: auto` to transition (use `grid-template-rows` or the new
  `interpolate-size`/`calc-size()`).
- Forgetting `animation-fill-mode: forwards` so the end state snaps back.
- A transformed parent breaking `position: fixed` children.
- Ignoring `prefers-reduced-motion`.

## Revision Points
1. Transition = state-to-state; animation = keyframed sequence.
2. Animate `transform` + `opacity` for GPU-accelerated 60fps.
3. Transform does not affect document flow; order of functions matters.
4. `transform` creates a containing block for fixed/absolute descendants.
5. Use `animation-fill-mode` to hold end states.
6. Always provide a `prefers-reduced-motion` fallback.

## Practice Exercises

1. **Basic — Hover transition.** Transition `background-color` and `transform` over 200ms, then lift the button with `translateY(-2px)` on `:hover`. Expected: a smooth color change and a 2px lift.
2. **Intermediate — Pulse animation.** Define `@keyframes pulse` with `scale`/`opacity`, apply `animation: pulse 1.5s ease-in-out infinite`, and pause it on hover. Expected: a looping pulse that pauses while hovered and holds its end state.
3. **Challenge — 3D flip with fallback.** Build a card flip using `perspective` and `rotateY(180deg)`, and wrap motion in a `prefers-reduced-motion: reduce` fallback. Expected: the card flips on hover, but switches instantly when reduced motion is requested.
