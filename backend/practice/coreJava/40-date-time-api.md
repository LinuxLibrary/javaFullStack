# 40 - Date and Time API (java.time) — Practice

Source: [40 - Date and Time API (java.time)](../../coreJava/notes/40-date-time-api.md)

## Practice Exercises

1. **Basic — Format a date.** Format `LocalDate.of(2026, 12, 12)` with `DateTimeFormatter.ofPattern("dd-MM-yyyy")`. Expected output: `12-12-2026`.
2. **Intermediate — Duration between times.** Compute `Duration.between(LocalTime.of(9, 0), LocalTime.of(17, 30))` and print `toMinutes()`. Expected: `510`.
3. **Challenge — Age and adjuster.** Use `Period.between(LocalDate.of(1999, 5, 20), LocalDate.of(2026, 5, 20))` for years, then `TemporalAdjusters.firstDayOfMonth()`. Expected: `27 years` and `2026-05-01`.
