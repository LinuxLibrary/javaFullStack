# 06 - HTML5 APIs & Modern HTML Features — Practice

Source: [06 - HTML5 APIs & Modern HTML Features](../../html/Notes/06-html5-apis-modern.md)

## Practice Exercises

1. **Basic — Data attributes and storage.** Create a product card with `data-id` and `data-price`; on click, read them via `dataset` and save the chosen theme to `localStorage`. Expected: clicking shows the correct values and the theme persists after page reload.
2. **Intermediate — Native interactive elements.** Build a FAQ using `<details>/<summary>` and a delete confirmation using `<dialog>` opened with `showModal()` and a `method="dialog"` form. Expected: FAQ expands/collapses natively and the dialog traps focus and closes with the chosen button value.
3. **Challenge — Mini SPA-like interaction.** Combine a `<template>` to render cards, `history.pushState` to update `?view=` when switching views, and a `popstate` handler to restore state. Expected: cards render from the template, URL updates without reload, and back/forward restores the correct view.
