# 07 - Custom Properties, Functions & Modern CSS — Practice

Source: [07 - Custom Properties, Functions & Modern CSS](../../css/notes/07-variables-functions-modern-css.md)

## Practice Exercises

1. **Basic — Design tokens.** Define `--brand` and `--space` on `:root`, then style a button with `var(--brand)` and `var(--space, 1rem)`. Expected: a themed button, with fallback spacing when the token is removed.
2. **Intermediate — Theme switch.** Override `--bg`/`--fg` under `[data-theme="dark"]` and toggle the attribute on `<html>`. Expected: colors switch instantly with no duplicated component rules.
3. **Challenge — Container-aware card.** Give a wrapper `container-type: inline-size`, switch the card to two columns at `@container (min-width: 400px)`, use a `clamp()` heading, and order styles with `@layer`. Expected: the card reflows by container width, the heading scales fluidly, and the utilities layer wins.
