# 15 - Deploying Spring Boot (Docker, CI/CD, Cloud)

## Overview
Spring Boot apps are typically packaged as executable JARs and deployed as
container images. A robust pipeline builds, tests, containerizes, and deploys
with the right configuration and observability.

## Why it matters
- Containers provide consistent runtime environments.
- CI/CD automates testing and deployment.
- Correct deployment avoids config/secret leaks and downtime.

## Diagram — Deployment pipeline
```mermaid
flowchart LR
    Code --> Build["mvn verify"] --> Image["docker build"] --> Push["push registry"]
    Push --> Deploy["kubectl / cloud deploy"] --> Monitor["health + metrics"]
```

## Build the executable jar
```bash
mvn clean verify
java -jar target/shop-1.0.0.jar
```

## Dockerfile (multi-stage)
```dockerfile
# Stage 1: build
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY . .
RUN ./mvnw -q clean package -DskipTests

# Stage 2: runtime
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/shop-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

## Smaller images with layertools
```dockerfile
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app
COPY target/shop.jar app.jar
RUN java -Djarmode=layertools -jar app.jar extract
COPY --from=build /app/dependencies/ ./
COPY --from=build /app/spring-boot-loader/ ./
COPY --from=build /app/snapshot-dependencies/ ./
COPY --from=build /app/application/ ./
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
```
Layer caching makes rebuilds faster.

## Docker Compose (app + DB)
```yaml
services:
  db:
    image: postgres:16
    environment:
      POSTGRES_DB: shop
      POSTGRES_USER: shop
      POSTGRES_PASSWORD: secret
    volumes:
      - pgdata:/var/lib/postgresql/data
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: prod
      DB_URL: jdbc:postgresql://db:5432/shop
    depends_on:
      - db
volumes:
  pgdata:
```

## Container JVM settings
```dockerfile
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0 -XX:+UseG1GC"
```
- Let the JVM respect container limits.
- Avoid hardcoding small `-Xmx`.

## Kubernetes deployment
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: shop
spec:
  replicas: 3
  selector:
    matchLabels: { app: shop }
  template:
    metadata:
      labels: { app: shop }
    spec:
      containers:
        - name: shop
          image: registry.example.com/shop:1.0.0
          ports:
            - containerPort: 8080
          envFrom:
            - secretRef: { name: shop-secrets }
          readinessProbe:
            httpGet: { path: /actuator/health/readiness, port: 8080 }
            initialDelaySeconds: 15
          livenessProbe:
            httpGet: { path: /actuator/health/liveness, port: 8080 }
            initialDelaySeconds: 30
          resources:
            limits: { memory: "512Mi", cpu: "500m" }
---
apiVersion: v1
kind: Service
metadata: { name: shop }
spec:
  selector: { app: shop }
  ports:
    - port: 80
      targetPort: 8080
```

## CI/CD (GitHub Actions)
```yaml
name: build
on:
  push:
    branches: [main]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
      - name: Build & test
        run: mvn -B verify
      - name: Build image
        run: docker build -t registry.example.com/shop:${{ github.sha }} .
      - name: Push image
        run: docker push registry.example.com/shop:${{ github.sha }}
```

## Environment configuration
- Externalize via env vars: `SPRING_DATASOURCE_URL`, `APP_JWT_SECRET`.
- Use cloud config/secret managers (Vault, AWS Secrets Manager).
- Never bake secrets into images.

## Zero-downtime deployments
- Multiple replicas + rolling updates.
- Readiness probes so traffic goes only to ready pods.
- Graceful shutdown (`server.shutdown=graceful`).
- DB migrations backward-compatible.

## Common Pitfalls
- Baking secrets into the image.
- Ignoring container memory limits (OOMKilled).
- Using `latest` tags (unreproducible).
- No readiness probe → traffic to unready pods.
- Running DB migrations at startup without coordination.

## Revision Points
1. Package as an executable JAR, deploy as a container.
2. Multi-stage Docker builds keep images small.
3. Kubernetes: Deployment + Service + probes + resource limits.
4. CI/CD automates build, test, image, deploy.
5. Externalize secrets and config.

## Practice Exercises

1. **Basic — Multi-stage Dockerfile.** Run `mvn clean package`, then build the note's two-stage image (`eclipse-temurin:21-jdk` build, `21-jre` runtime) and run it.
Expected output: `docker run -p 8080:8080 shop` serves the API on port 8080.

2. **Intermediate — Compose app + Postgres.** Write `docker-compose.yml` with a `postgres:16` db and the app, passing `SPRING_PROFILES_ACTIVE=prod` and `DB_URL=jdbc:postgresql://db:5432/shop`.
Expected: `docker compose up` starts both and the app connects to `db`.

3. **Challenge — Zero-downtime rollout.** Deploy to Kubernetes with 3 replicas, readiness/liveness probes on `/actuator/health/*`, secrets via `envFrom`, and graceful shutdown, then apply a rolling update.
Expected: pods roll one at a time with no failed requests and no `OOMKilled`.
