# 01 - Git & Version Control — Practice

Source: [01 - Git & Version Control](../notes/01-git.md)

## Practice Exercises

1. **Basic — Create a repo and make a commit.** Run:
   ```bash
   mkdir demo-git && cd demo-git && git init
   echo "hello" > hello.txt
   git add hello.txt && git commit -m "Add hello file"
   git log --oneline
   ```
   Expected output: one commit line like `abc1234 Add hello file`.

2. **Intermediate — Branch, merge, and inspect graph.** From the same repo:
   ```bash
   git switch -c feature/greeting
   echo "hi there" >> hello.txt
   git commit -am "Update greeting"
   git switch main && git merge feature/greeting
   git log --oneline --graph -3
   ```
   Expected: graph shows the feature commit merged into `main` and `hello.txt` contains both lines.

3. **Challenge — Safely undo a pushed-style mistake.** Simulate a bad commit and revert it:
   ```bash
   echo "secret=123" > .env && git add .env && git commit -m "Add env"
   git revert HEAD --no-edit
   git log --oneline -2
   ```
   Expected: a new revert commit on top (history preserved) and `.env` removed from the working tree; the original bad commit remains in history.
