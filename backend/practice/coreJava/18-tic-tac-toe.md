# 18 - Tic Tac Toe (Game Loop & Win Detection) — Practice

Source: [18 - Tic Tac Toe (Game Loop & Win Detection)](../../coreJava/notes/18-tic-tac-toe.md)

## Practice Exercises

1. **Basic — Print a 3x3 board from an array.** Given `String[] cells = {"X","O","X","","O","","X","","O"}`, write a method that prints the board in 3 rows using a loop (empty cells shown as `-`). Expected output: `X | O | X` / `- | O | -` / `X | - | O` (one row per line).
2. **Intermediate — Detect a winner.** Write `static String winner(String[] c)` that returns `"X"`, `"O"`, or `"None"` by checking all 8 win combinations (3 rows, 3 cols, 2 diagonals). For `{"X","X","X","O","O","","","",""}` return `"X"`. Expected: `X`.
3. **Challenge — Validate and place a move.** Write a method `place(String[] cells, int pos1to9, String player)` that returns `true` and places the mark only if `pos1to9` is 1-9 and the target cell is empty; otherwise returns `false`. Test placing `"X"` at 5 on an empty board (true), then `"O"` at 5 (false), then `"O"` at 10 (false). Expected: `true, false, false`.
