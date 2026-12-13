# 42 - Optional, Regular Expressions & Miscellaneous APIs — Practice

Source: [42 - Optional, Regular Expressions & Miscellaneous APIs](../../coreJava/notes/42-optional-regex.md)

## Practice Exercises

1. **Basic — Optional default.** Implement `findName(long id)` returning `Optional.of("Arjun")` for `1` else `Optional.empty()`, then call `orElse("Unknown")` with `2`. Expected output: `Unknown`.
2. **Intermediate — Find phone numbers.** Compile `Pattern.compile("\\d{5}\\s\\d{5}")` once and `find()` all matches in `"Call 98765 43210 or 12345 67890"`. Expected: `98765 43210` then `12345 67890`.
3. **Challenge — Secure token.** Fill a 16-byte array with `SecureRandom.nextBytes`, hex-encode it, and validate against `[0-9a-f]{32}`. Expected: `valid=true` (token length 32).
