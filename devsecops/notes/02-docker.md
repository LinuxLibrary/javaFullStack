# 02 - Docker (Containers & Images)

## Overview
Docker packages an application and its dependencies into a **container** — a
lightweight, isolated process using OS-level virtualization. Images are built
from a `Dockerfile`; containers are running instances of images.

## Why it matters
- "Works on my machine" disappears — same image everywhere.
- Fast, reproducible deployments.
- Foundation for Kubernetes and modern CI/CD.

## Diagram — Docker architecture
```mermaid
flowchart LR
    CLI["docker CLI"] --> Daemon["Docker Daemon"]
    Daemon --> Images["Images"]
    Daemon --> Containers["Containers"]
    Daemon --> Registry["Registry (Docker Hub)"]
    Images -->|run| Containers
    Registry -->|pull| Images
```

## Image vs container
| Concept | Analogy |
|---------|---------|
| Image | Class / blueprint |
| Container | Object / instance |
| Dockerfile | Recipe |
| Registry | Image warehouse |

## Mental model of layers
```mermaid
flowchart TD
    L4["Container writable layer"] --> L3["RUN mvn package"]
    L3 --> L2["COPY source"]
    L2 --> L1["FROM openjdk:21"]
```
Each instruction creates a cached layer; unchanged layers are reused.

## Essential commands
```bash
docker build -t shop:1.0 .
docker images
docker run -d -p 8080:8080 --name shop shop:1.0
docker ps
docker logs shop
docker exec -it shop sh
docker stop shop && docker rm shop
docker rmi shop:1.0
```

## Dockerfile instructions
| Instruction | Purpose |
|-------------|---------|
| `FROM` | Base image |
| `WORKDIR` | Set working directory |
| `COPY` / `ADD` | Copy files |
| `RUN` | Execute at build time |
| `ENV` | Environment variable |
| `ARG` | Build-time argument |
| `EXPOSE` | Document port |
| `ENTRYPOINT` | Main executable |
| `CMD` | Default args |
| `USER` | Run as non-root |

### Example
```dockerfile
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/shop.jar app.jar
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75"
EXPOSE 8080
USER 1000
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

## ENTRYPOINT vs CMD
```dockerfile
ENTRYPOINT ["java", "-jar", "app.jar"]
CMD ["--spring.profiles.active=prod"]
```
- `ENTRYPOINT` = fixed command.
- `CMD` = default arguments (overridable at `docker run`).

## Ports & volumes
```bash
docker run -d -p 8080:8080 shop
docker run -v pgdata:/var/lib/postgresql/data postgres:16
docker run -v $(pwd)/config:/app/config shop
```
- `-p host:container` publishes ports.
- Named volumes persist data; bind mounts share host directories.

## Network
```bash
docker network create shopnet
docker run --network shopnet --name db postgres
docker run --network shopnet -e DB_HOST=db shop
```
Containers on the same user-defined network resolve each other by name.

## Environment & secrets
```bash
docker run -e SPRING_PROFILES_ACTIVE=prod shop
docker run --env-file .env shop
```
Never bake secrets into images; use runtime env/secret stores.

## Multi-stage builds
```dockerfile
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn -q package -DskipTests

FROM eclipse-temurin:21-jre
COPY --from=build /src/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```
Build tooling stays out of the final image → smaller and safer.

## Docker Compose
```yaml
services:
  db:
    image: postgres:16
    environment:
      POSTGRES_PASSWORD: secret
    volumes: [pgdata:/var/lib/postgresql/data]
  app:
    build: .
    ports: ["8080:8080"]
    environment:
      DB_HOST: db
    depends_on: [db]
volumes:
  pgdata:
```
```bash
docker compose up -d
docker compose ps
docker compose logs -f
docker compose down
```

## Image size & security best practices
- Use slim/alpine/distroless base images.
- Multi-stage builds.
- Run as a **non-root** user.
- Pin base image versions (not `latest`).
- `.dockerignore` to exclude `target/`, `.git/`, secrets.
- Scan images (Trivy, Grype) in CI.
- One process per container.

## Common Pitfalls
- Copying `target/` or `.git/` into the image.
- Running as root.
- Secrets in `ENV`/`ARG`.
- Using `latest` tags.
- Large images slowing deployments.
- Storing state in the container filesystem (use volumes).

## Revision Points
1. Image = blueprint, container = running instance.
2. Dockerfile instructions create cached layers.
3. Multi-stage builds keep images small.
4. Compose orchestrates multi-container apps locally.
5. Run non-root, pin versions, scan images.

## Practice Exercises

1. **Basic — Build and run a tiny image.** Create `Dockerfile` and run it:
   ```bash
   cat > Dockerfile <<'EOF'
   FROM eclipse-temurin:21-jre
   WORKDIR /app
   COPY app.jar app.jar
   ENTRYPOINT ["java","-jar","app.jar"]
   EOF
   docker build -t hello:1.0 .
   docker run --rm hello:1.0
   ```
   Expected output: the container prints your app's startup/output (e.g. `Hello from Docker`) then exits; `docker images hello:1.0` lists the image.

2. **Intermediate — Use volumes and ports.** Run an nginx container with a bind mount:
   ```bash
   mkdir -p site && echo "<h1>Hi Docker</h1>" > site/index.html
   docker run -d --name web -p 8080:80 -v $(pwd)/site:/usr/share/nginx/html:ro nginx:1.27
   curl -s http://localhost:8080
   docker rm -f web
   ```
   Expected: `curl` prints `<h1>Hi Docker</h1>`.

3. **Challenge — Multi-stage build for a Java app.** Build a smaller runtime image:
   ```dockerfile
   FROM maven:3.9-eclipse-temurin-21 AS build
   WORKDIR /src
   COPY . .
   RUN mvn -q -DskipTests package
   FROM eclipse-temurin:21-jre
   COPY --from=build /src/target/*.jar /app.jar
   USER 1000
   ENTRYPOINT ["java","-jar","/app.jar"]
   ```
   Expected: `docker build -t shop:ms .` succeeds and the final image is much smaller than the build image (`docker images` shows no Maven tooling in the runtime layer).
