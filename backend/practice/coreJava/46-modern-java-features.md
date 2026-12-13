# 46 - Modern Java Features (8 → 21) — Practice

Source: [46 - Modern Java Features (8 → 21)](../../coreJava/notes/46-modern-java-features.md)

## Practice Exercises

1. **Basic — `var` and text block.** Use `var` for an `ArrayList<String>` and a text block holding a two-line JSON snippet; print both. Expected: type inferred as `ArrayList<String>`; JSON keeps its newlines.
2. **Intermediate — Switch expression.** Map a `DayOfWeek` (and `null`) to `"weekday"`/`"weekend"`/`"none"` using an arrow `switch` expression with `case null`. Expected: `SAT → weekend`, `null → none`.
3. **Challenge — Sealed + record + pattern switch.** Define `sealed interface Shape permits Circle, Square`, records for each, and a `switch` computing `area` with no `default`. Expected: `Circle(2)` → `12.56` (rounded).
