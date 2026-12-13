# 03 - Random Numbers & Interactive Prompts — Practice

Source: [03 - Random Numbers & Interactive Prompts](../../coreJava/notes/03-random-and-interaction.md)

## Practice Exercises

1. **Basic — Dice roll.** Use `Random.nextInt(6)` to simulate a 6-sided die roll and print the result in the range 1-6 (e.g., when the generated value is 3, output `You rolled: 4`). Expected output: `You rolled: <1-6>`.
2. **Intermediate — Random addition quiz.** Generate two numbers with `new Random()` in the range 1-20 (`nextInt(20) + 1`), prompt the user for their sum using `Scanner`, and print `Correct!` or `Wrong, answer was <sum>`. For inputs `7` and `9` with user answer `16`, expected: `Correct!`.
3. **Challenge — Interactive lucky draw.** Ask the user to press Enter (`scanner.nextLine()`), generate a lucky number between 100 and 999 using `100 + r.nextInt(900)`, and print `Your lucky number: 742` style output; also show a derived prize tier (`500+` => `Gold`, else `Silver`). Expected output: `Your lucky number: <100-999>` and `Tier: Gold` or `Tier: Silver`.
