# 06 - Transitions, Transforms & Animations — Practice

Source: [06 - Transitions, Transforms & Animations](../../css/notes/06-transitions-transforms-animations.md)

## Practice Exercises

1. **Basic — Hover transition.** Transition `background-color` and `transform` over 200ms, then lift the button with `translateY(-2px)` on `:hover`. Expected: a smooth color change and a 2px lift.
2. **Intermediate — Pulse animation.** Define `@keyframes pulse` with `scale`/`opacity`, apply `animation: pulse 1.5s ease-in-out infinite`, and pause it on hover. Expected: a looping pulse that pauses while hovered and holds its end state.
3. **Challenge — 3D flip with fallback.** Build a card flip using `perspective` and `rotateY(180deg)`, and wrap motion in a `prefers-reduced-motion: reduce` fallback. Expected: the card flips on hover, but switches instantly when reduced motion is requested.
