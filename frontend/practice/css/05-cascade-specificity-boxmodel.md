# 05 - Cascade, Specificity & The Box Model — Practice

Source: [05 - Cascade, Specificity & The Box Model](../../css/notes/05-cascade-specificity-boxmodel.md)

## Practice Exercises

1. **Basic — Predict the winner.** Give `#nav .link` and `.nav .link` conflicting `color` declarations, then predict which applies before testing. Expected: `#nav .link` wins; compare as `(1,1,0)` vs `(0,2,0)`.
2. **Intermediate — Margin collapse.** Stack `.a { margin-bottom: 30px; }` and `.b { margin-top: 20px; }`. Expected: a 30px gap, not 50px; inside a flex container the margins no longer collapse.
3. **Challenge — Refactor specificity.** Replace a deep `!important` selector with BEM classes and a `:where()` reset, then override a rule. Expected: identical visuals with lower specificity and no `!important`.
