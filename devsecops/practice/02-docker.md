# 02 - Docker (Containers & Images) — Practice

Source: [02 - Docker (Containers & Images)](../notes/02-docker.md)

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
