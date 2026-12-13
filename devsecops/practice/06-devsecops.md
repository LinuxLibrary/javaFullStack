# 06 - DevSecOps (Shift-Left Security) — Practice

Source: [06 - DevSecOps (Shift-Left Security)](../notes/06-devsecops.md)

## Practice Exercises

1. **Basic — Scan image and repo.** Run `trivy image nginx:1.25` and `gitleaks detect --source .`. Expected: a vulnerability report with severity counts and no leaked secrets.
2. **Intermediate — Dependency gate.** Add the OWASP `dependency-check-maven` plugin, run `mvn verify`, and configure it to fail on CVSS ≥ 7. Expected: the build fails when a dependency has a critical CVE.
3. **Challenge — Security pipeline.** In CI run gitleaks → SCA → image scan for a PR that adds a hardcoded AWS key and a vulnerable dependency. Expected: the PR is blocked at the secret-scan stage with an actionable report.
