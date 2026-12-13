# 10 - `while` Loop Game Logic — Practice

Source: [10 - `while` Loop Game Logic](../../coreJava/notes/10-while-loop-game.md)

## Practice Exercises

1. **Basic — Countdown with while.** Start at `n=5` and use a `while` loop to print numbers down to 1, then `Go!`. Expected output: `5 4 3 2 1 Go!` (one per line or space-separated).
2. **Intermediate — Sum until zero.** Read integers repeatedly with `Scanner` inside a `while` loop until the user enters `0`; print the running total. For inputs `10, 20, 5, 0`, expected output: `Sum: 35`.
3. **Challenge — Number guessing with limited chances.** Generate a number 1-50 with `Random.nextInt(50) + 1`, give the user 5 chances in a `while` loop, print `Too high`/`Too low` hints, `break` on correct guess, and print `Game over! The number was: <n>` when chances are exhausted. Expected behavior: correct guess -> `Wow you are a genius!!!`; no success in 5 tries -> `Game over! The number was: <n>`.
