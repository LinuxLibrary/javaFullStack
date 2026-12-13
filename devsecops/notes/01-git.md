# 01 - Git & Version Control

## Overview
Git is a distributed version control system that tracks changes as a graph of
commits. Each commit is a snapshot with a parent, identified by a SHA hash.
Understanding the three areas (working tree, staging, repository) and branching
is essential for collaborative development.

## Why it matters
- Every professional workflow depends on Git.
- Branching enables parallel features and safe experimentation.
- CI/CD pipelines trigger from Git events.

## Diagram — Git areas & flow
```mermaid
flowchart LR
    WT["Working Tree"] -->|git add| Stage["Staging Area (index)"]
    Stage -->|git commit| Repo["Local Repository"]
    Repo -->|git push| Remote["Remote (GitHub)"]
    Remote -->|git pull/fetch| Repo
    Repo -->|git checkout| WT
```

## Core commands
```bash
git init
git clone git@github.com:org/repo.git
git status
git add .                 # stage all
git add file.java         # stage one
git commit -m "message"
git log --oneline --graph
git diff                  # unstaged changes
git diff --staged         # staged changes
```

## Branching
```bash
git branch                 # list
git switch -c feature/x    # create + switch
git switch main
git merge feature/x
git branch -d feature/x
```
```mermaid
gitGraph
    commit id: "init"
    branch feature/x
    commit id: "feat1"
    commit id: "feat2"
    checkout main
    commit id: "hotfix"
    merge feature/x
```

## Remote operations
```bash
git remote -v
git remote add origin git@github.com:org/repo.git
git push -u origin main
git fetch origin
git pull --rebase origin main
```

## Merge vs Rebase
| Aspect | Merge | Rebase |
|--------|-------|--------|
| History | Preserves, adds merge commit | Linear |
| Safety | Safe on shared branches | Rewrites history |
| Use | Integrate branches | Clean local history |

```mermaid
flowchart TB
    subgraph Merge
        M1[A] --> M2[B] --> MM[Merge commit]
        M1 --> M3[C] --> MM
    end
    subgraph Rebase
        R1[A] --> R3["C'"] --> R2["B'"] 
    end
```

**Rule**: never rebase commits already pushed to a shared branch.

## Resolving conflicts
```bash
git pull
# edit files, remove <<<<<<< ======= >>>>>>> markers
git add resolved-file
git commit
```
```bash
git merge --abort     # bail out
```

## Undoing changes
| Goal | Command |
|------|---------|
| Discard working changes | `git restore file` |
| Unstage | `git restore --staged file` |
| Amend last commit | `git commit --amend` |
| Undo last commit (keep changes) | `git reset --soft HEAD~1` |
| Undo last commit (discard) | `git reset --hard HEAD~1` |
| Revert a pushed commit | `git revert <sha>` |
| Stash work | `git stash` / `git stash pop` |

`reset` rewrites local history; `revert` creates a new commit (safe for shared
branches).

## Tags
```bash
git tag v1.0.0
git tag -a v1.0.0 -m "release"
git push origin v1.0.0
```

## `.gitignore`
```gitignore
target/
*.class
.env
.idea/
.DS_Store
```
Never commit secrets, build artifacts, or IDE files.

## Commit best practices
- Small, focused commits.
- Imperative subject line (`Add user validation`), ≤ 50 chars.
- Body explains **why**, not what.
- Reference issues (`Closes #42`).
- Do not commit secrets or large binaries.

## GitHub workflow (PR-based)
```mermaid
flowchart LR
    Branch["feature branch"] --> PR["Pull Request"]
    PR --> Review["Code review"]
    Review --> CI["CI checks"]
    CI --> Merge["Merge to main"]
```

## Conventional Commits
```
feat: add JWT authentication
fix: handle null email in login
docs: update README
refactor: extract payment service
test: cover order cancellation
chore: bump dependencies
```

## Common Pitfalls
- Committing secrets / `.env` files.
- Force-pushing shared branches.
- Rebasing public history.
- Huge commits mixing unrelated changes.
- Not pulling before pushing (noise merges).
- Editing files in detached HEAD and losing commits.

## Revision Points
1. Git tracks snapshots, not diffs.
2. Three areas: working tree → index → repository.
3. Branch + PR workflow is standard.
4. Rebase local, merge shared.
5. `revert` is safe for public history; `reset` is not.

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
