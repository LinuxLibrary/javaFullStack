# 03 - CI/CD with Jenkins & GitHub Actions

## Overview
Continuous Integration (CI) builds and tests every change; Continuous
Delivery/Deployment (CD) automatically releases validated builds. Jenkins and
GitHub Actions are popular automation engines for these pipelines.

## Why it matters
- Catches integration bugs early.
- Automates repetitive build/test/deploy steps.
- Enables fast, safe releases.

## Diagram — CI/CD flow
```mermaid
flowchart LR
    Commit --> Trigger["Pipeline trigger"]
    Trigger --> Build --> Test --> Scan["Security scan"]
    Scan --> Package --> Deploy["Deploy (staging/prod)"]
    Deploy --> Verify
```

## Jenkins
Jenkins is an extensible automation server built around **jobs** and
**pipelines**.

### Architecture
```mermaid
flowchart LR
    Dev["Developer push"] --> SCM["Git"]
    SCM -->|webhook| Jenkins["Jenkins Controller"]
    Jenkins --> Agent1["Agent 1"]
    Jenkins --> Agent2["Agent 2"]
    Agent1 --> Build
    Agent2 --> Tests
```

### Declarative pipeline (`Jenkinsfile`)
```groovy
pipeline {
    agent any

    environment {
        IMAGE = "registry.example.com/shop:${env.BUILD_NUMBER}"
    }

    stages {
        stage('Checkout') {
            steps { checkout scm }
        }
        stage('Build') {
            steps { sh 'mvn -B clean package' }
        }
        stage('Test') {
            steps { sh 'mvn test' }
            post { always { junit 'target/surefire-reports/*.xml' } }
        }
        stage('Docker Image') {
            steps {
                sh "docker build -t ${IMAGE} ."
                sh "docker push ${IMAGE}"
            }
        }
        stage('Deploy') {
            when { branch 'main' }
            steps { sh './deploy.sh ${IMAGE}' }
        }
    }

    post {
        success { echo 'Pipeline succeeded' }
        failure { echo 'Pipeline failed' }
    }
}
```

### Credentials
- Store secrets in Jenkins **Credentials** (`withCredentials`).
- Never hardcode tokens in the `Jenkinsfile`.

```groovy
withCredentials([string(credentialsId: 'docker-token', variable: 'TOKEN')]) {
    sh 'echo $TOKEN | docker login -u user --password-stdin'
}
```

## GitHub Actions
Workflows live in `.github/workflows/*.yml` and run on GitHub-hosted or
self-hosted runners.

```yaml
name: ci
on:
  push:
    branches: [main]
  pull_request:

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
          cache: maven
      - name: Build & test
        run: mvn -B verify
      - name: Upload test report
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: surefire
          path: target/surefire-reports
```

## Pipeline stages explained
| Stage | Purpose |
|-------|---------|
| Checkout | Fetch source |
| Build | Compile/package |
| Test | Unit/integration tests |
| Static analysis | Lint, SonarQube |
| Security scan | Dependency/image scan |
| Package | Docker image |
| Push | Registry |
| Deploy | Environment |
| Verify | Smoke tests |

## Branching strategies
| Strategy | Notes |
|----------|-------|
| Git Flow | `main`, `develop`, feature/release/hotfix |
| GitHub Flow | `main` + short-lived feature branches + PRs |
| Trunk-based | Frequent small commits to `main` + feature flags |

## Pipeline as code benefits
- Versioned with the app.
- Reviewable via pull requests.
- Reproducible.

## Quality & security gates
- Fail on test failures.
- Enforce coverage thresholds.
- Block on critical vulnerabilities (SAST/DAST, Trivy).
- Require approvals before production.

## Common Pitfalls
- Storing secrets in the pipeline file.
- Flaky tests blocking builds.
- No caching → slow pipelines.
- Deploying without tests/gates.
- Long-lived feature branches → painful merges.
- Not pinning action versions (`@v4` vs `@main`).

## Revision Points
1. CI = build + test on every change; CD = automated release.
2. Jenkins pipelines are `Jenkinsfile` (Groovy).
3. GitHub Actions use workflow YAML + runners.
4. Secrets belong in credential stores.
5. Gate deployments on tests and security scans.
