# 15 - Deploying Spring Boot (Docker, CI/CD, Cloud) — Practice

Source: [15 - Deploying Spring Boot (Docker, CI/CD, Cloud)](../../spring/notes/15-deployment.md)

## Practice Exercises

1. **Basic — Multi-stage Dockerfile.** Run `mvn clean package`, then build the note's two-stage image (`eclipse-temurin:21-jdk` build, `21-jre` runtime) and run it.
Expected output: `docker run -p 8080:8080 shop` serves the API on port 8080.

2. **Intermediate — Compose app + Postgres.** Write `docker-compose.yml` with a `postgres:16` db and the app, passing `SPRING_PROFILES_ACTIVE=prod` and `DB_URL=jdbc:postgresql://db:5432/shop`.
Expected: `docker compose up` starts both and the app connects to `db`.

3. **Challenge — Zero-downtime rollout.** Deploy to Kubernetes with 3 replicas, readiness/liveness probes on `/actuator/health/*`, secrets via `envFrom`, and graceful shutdown, then apply a rolling update.
Expected: pods roll one at a time with no failed requests and no `OOMKilled`.
