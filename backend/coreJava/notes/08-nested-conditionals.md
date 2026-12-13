# 08 - Nested Conditionals (Leap Year, Day Mapping, Largest Number)

## Overview
Nested conditionals allow you to make decisions based on multiple layers of logic. They are useful when later checks depend on earlier outcomes.

## Why it matters
Many real-world decisions depend on a sequence of checks (e.g., validation rules, configuration hierarchies). Nested logic is how you express those layered decisions.

## Key Concepts
- A leap year is:
  - divisible by 4 AND (not divisible by 100 OR divisible by 400).
- Use nested `if` blocks when a decision depends on a previous one.
- For mapping values (like days of the week), `else if` chains let you select one of many cases.

## Common Pitfalls
- Too much nesting makes code hard to read; consider extracting logic into well-named methods.
- Forgetting to handle invalid input (e.g., day numbers outside 1-7).

## How it works
Nested conditionals evaluate each `if` condition only when its containing condition is true. This allows you to build multi-step logic (e.g., first verify a year is divisible by 100, then check divisibility by 400).

## Example snippet (leap year check)
```java
if (year % 100 == 0) {
    if (year % 400 == 0) System.out.println("Leap year");
    else System.out.println("Not a leap year");
} else {
    if (year % 4 == 0) System.out.println("Leap year");
    else System.out.println("Not a leap year");
}
```

## Example files
- [code/C26/LeapYear.java](../code/C26/LeapYear.java) (nested `if` for leap-year rules)
- [code/C26/Day.java](../code/C26/Day.java) (multiple `else if` branches for day mapping)
- [code/C26/Largest.java](../code/C26/Largest.java) (nested comparisons for finding the largest number)

## Practice Exercises

1. **Basic — Day name from number.** Read a day number (input: `3`) and use an `if / else if / else` chain to print the day name; print `Invalid day` for values outside 1-7. Expected output: `Wednesday`.
2. **Intermediate — Leap year checker.** Read a year (input: `1900`, then `2000`) and apply nested rules: divisible by 100 requires divisibility by 400, otherwise divisible by 4 is a leap year. Expected output: `1900 -> Not a leap year`, `2000 -> Leap year`.
3. **Challenge — Largest of three using nested if.** Read three numbers `45, 12, 45` and determine the largest using nested `if` (not `Math.max`), handling the tie case clearly. Expected output: `Largest: 45` (and report `Tie for largest` when top two are equal).
