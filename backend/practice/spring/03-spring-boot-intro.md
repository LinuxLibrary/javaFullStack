# 03 - Spring Boot: Auto-configuration & Starters — Practice

Source: [03 - Spring Boot: Auto-configuration & Starters](../../spring/notes/03-spring-boot-intro.md)

## Practice Exercises

1. **Basic — Boot a web app.** Create a Spring Boot app with `spring-boot-starter-web` and a controller that serves `GET /api/hello` returning `"Hello, Boot"`.
   ```bash
   curl http://localhost:8080/api/hello
   ```
   Expected output: `Hello, Boot` (served by embedded Tomcat on port 8080).

2. **Intermediate — Type-safe config.** Add `app.mail.host=smtp.local` and `app.mail.port=587` to `application.yml`, bind them with `@ConfigurationProperties(prefix="app.mail")` record `MailProperties`, and expose `GET /api/mail-config`. Expected: `{"host":"smtp.local","port":587}`.

3. **Challenge — Profile-specific port & property.** Configure `application-dev.yml` with `server.port=9090` and `app.feature.banner=true`. Run with `--spring.profiles.active=dev` and read the property in a `CommandLineRunner` that logs it. Expected: app starts on `:9090` and logs `banner=true`.
