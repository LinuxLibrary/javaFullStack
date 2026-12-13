# 21 - Strings in Java (Immutability & String Pool) — Practice

Source: [21 - Strings in Java (Immutability & String Pool)](../../coreJava/notes/21-strings.md)

## Practice Exercises

1. **Basic — Palindrome check with String methods.** Read a word like `"Level"` and check if it is a palindrome ignoring case (use `toLowerCase()`, `charAt()`, or `new StringBuilder(s).reverse()`). Expected output for `"Level"`: `true`.
2. **Intermediate — Word count and replace.** Given `String s = "Java is fun and Java is powerful";`, count how many times `"Java"` appears (use `indexOf` in a loop or `split`) and produce a new string replacing `"Java"` with `"Python"`. Expected: `count=2`, `Python is fun and Python is powerful`.
3. **Challenge — Parse CSV line.** Given `String line = "  Arjun, 25, Bengaluru  ";`, trim it, split by `","`, trim each token, and build a formatted string using `String.format("Name=%s|Age=%d|City=%s", ...)`. Parse age with `Integer.parseInt`. Expected output: `Name=Arjun|Age=25|City=Bengaluru`.
