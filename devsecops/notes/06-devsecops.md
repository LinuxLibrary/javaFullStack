# 06 - DevSecOps (Shift-Left Security)

## Overview
DevSecOps integrates security into every stage of the software lifecycle
instead of bolting it on at the end. "Shift left" means finding and fixing
vulnerabilities early — in code, dependencies, containers, and infrastructure.

## Why it matters
- Breaches are costly; security defects are cheapest when caught early.
- Compliance and supply-chain regulations demand traceable security.
- Automated scanning scales security across fast-moving teams.

## Diagram — Security across the pipeline
```mermaid
flowchart LR
    Code["Code"] -->|SAST, secrets| Build["Build"]
    Build -->|SCA, SBOM| Test["Test"]
    Test -->|DAST| Package["Image scan"]
    Package -->|signing| Deploy["Deploy"]
    Deploy -->|runtime + monitoring| Run["Runtime"]
```

## Core practices
| Practice | Tool examples |
|----------|---------------|
| SAST (source scan) | SonarQube, Semgrep, CodeQL |
| SCA (dependencies) | OWASP Dependency-Check, Dependabot, Snyk |
| Secret scanning | gitleaks, TruffleHog, GitHub secret scanning |
| Container scanning | Trivy, Grype, Clair |
| IaC scanning | Checkov, tfsec, kube-bench |
| DAST (running app) | OWASP ZAP, Burp |
| Runtime protection | Falco, AppArmor/SELinux |

## 1. Secure coding (SAST)
Common vulnerability classes:
- Injection (SQL, command, LDAP)
- Broken access control
- XSS
- Insecure deserialization
- Sensitive data exposure
- Security misconfiguration

Java specifics:
- Use `PreparedStatement` (no string-built SQL).
- Encode output (`HtmlUtils.htmlEscape`, Thymeleaf `th:text`).
- Validate input (`@Valid` + constraints).
- Never deserialize untrusted data.
- Use strong password hashing (BCrypt/Argon2).

## 2. Dependency security (SCA)
```xml
<plugin>
    <groupId>org.owasp</groupId>
    <artifactId>dependency-check-maven</artifactId>
    <version>9.0.9</version>
    <executions>
        <execution>
            <goals><goal>check</goal></goals>
        </execution>
    </executions>
</plugin>
```
- Pin versions and update regularly.
- Generate an SBOM (CycloneDX).
- Fail builds on critical CVEs.

## 3. Secret management
- Never commit secrets; rotate anything that leaked.
- Scan history (gitleaks), not just the working tree.
- Use vaults: HashiCorp Vault, AWS Secrets Manager, Kubernetes Secrets +
  encryption.
- Inject at runtime, not build time.

## 4. Container security
```bash
trivy image registry.example.com/shop:1.0.0
```
- Minimal base images (distroless/alpine).
- Non-root user.
- Read-only filesystem where possible.
- Pin digests (`@sha256:...`).
- Sign images (cosign) and verify before deploy.
- Enforce admission policies (OPA/Gatekeeper).

## 5. Infrastructure as Code security
```bash
checkov -d terraform/
tfsec terraform/
kube-bench run
```
- Least-privilege IAM.
- No public buckets/databases.
- Encrypt at rest and in transit.
- Network policies in Kubernetes.

## 6. Runtime security
- Monitor for anomalies (Falco).
- Rate limiting and WAF at the edge.
- Centralized logs + alerting.
- Regular patching.

## OWASP Top 10 (summary)
| Risk | Mitigation |
|------|-----------|
| Broken access control | Server-side authz checks |
| Cryptographic failures | TLS, strong hashing |
| Injection | Parameterized queries, validation |
| Insecure design | Threat modeling |
| Security misconfiguration | Hardened defaults |
| Vulnerable components | SCA + patching |
| Auth failures | MFA, secure sessions |
| Data integrity failures | Signed artifacts |
| Logging/monitoring failures | Centralized logs, alerts |
| SSRF | Allowlists, network egress control |

## Threat modeling (STRIDE)
| Category | Example |
|----------|---------|
| Spoofing | Stolen credentials |
| Tampering | Modified payloads |
| Repudiation | Missing audit logs |
| Information disclosure | Leaked secrets |
| Denial of service | Resource exhaustion |
| Elevation of privilege | Role bypass |

## Supply-chain security
```mermaid
flowchart LR
    Source --> Build --> Artifact --> Registry --> Deploy
    Signed["Signed commits"] -.-> Source
    SBOM["SBOM"] -.-> Artifact
    Cosign["Image signing"] -.-> Registry
    Verify["Admission verify"] -.-> Deploy
```

## Common Pitfalls
- Scanning only at release, not per commit.
- Ignoring transitive dependency vulnerabilities.
- Security gates that block everything → teams bypass them.
- Secrets in CI logs or Docker layers.
- Treating security as a one-time audit.

## Revision Points
1. Shift left = security early and continuously.
2. SAST/SCA/DAST/image/IaC scanning cover different layers.
3. Never commit secrets; scan history.
4. Containers: non-root, minimal, signed, scanned.
5. Automate gates but keep them actionable.

## Practice Exercises

1. **Basic — Scan image and repo.** Run `trivy image nginx:1.25` and `gitleaks detect --source .`. Expected: a vulnerability report with severity counts and no leaked secrets.
2. **Intermediate — Dependency gate.** Add the OWASP `dependency-check-maven` plugin, run `mvn verify`, and configure it to fail on CVSS ≥ 7. Expected: the build fails when a dependency has a critical CVE.
3. **Challenge — Security pipeline.** In CI run gitleaks → SCA → image scan for a PR that adds a hardcoded AWS key and a vulnerable dependency. Expected: the PR is blocked at the secret-scan stage with an actionable report.
