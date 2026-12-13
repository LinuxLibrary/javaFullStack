# 03 - CI/CD with Jenkins & GitHub Actions — Practice

Source: [03 - CI/CD with Jenkins & GitHub Actions](../notes/03-ci-cd.md)

## Practice Exercises

1. **Basic — Write a minimal GitHub Actions CI.** Create `.github/workflows/ci.yml`:
   ```yaml
   name: ci
   on: [push]
   jobs:
     build:
       runs-on: ubuntu-latest
       steps:
         - uses: actions/checkout@v4
         - uses: actions/setup-java@v4
           with: { distribution: temurin, java-version: '21', cache: maven }
         - run: mvn -B verify
   ```
   Expected: on push, the workflow runs and shows a green "build" job when tests pass.

2. **Intermediate — Add a test report artifact and branch gate.** Extend the workflow:
   ```yaml
   - name: Upload surefire
     if: always()
     uses: actions/upload-artifact@v4
     with: { name: surefire, path: target/surefire-reports }
   ```
   And in a Jenkinsfile gate deploy: `when { branch 'main' }`. Expected: artifacts are downloadable for every run; deploy stage executes only on `main`.

3. **Challenge — Inject a secret safely.** In GitHub Actions, use a repository secret:
   ```yaml
   - name: Login
     env:
       TOKEN: ${{ secrets.REGISTRY_TOKEN }}
     run: echo "$TOKEN" | docker login registry.example.com -u user --password-stdin
   ```
   Expected: pipeline authenticates without printing the token; removing the secret causes the step to fail with an empty/undefined credential (no secret leaked in logs).
