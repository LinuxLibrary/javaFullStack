# 03 - Spring Boot: Auto-configuration & Starters

## Overview
Spring Boot removes boilerplate by providing **starters** (curated
dependencies), **auto-configuration** (sensible defaults), and an **embedded
server**. A single `@SpringBootApplication` boots a production-ready app.

## Why it matters
- Spring Boot is the de-facto standard for new Spring apps.
- Understanding auto-configuration explains "magic" behavior.
- Embedded server + starters accelerate development and deployment.

## Diagram — Spring Boot startup
```mermaid
flowchart LR
    Main["main() → SpringApplication.run"] --> Context["Create ApplicationContext"]
    Context --> Scan["Component scan"]
    Scan --> Auto["Auto-configuration<br/>@EnableAutoConfiguration"]
    Auto --> Embedded["Start embedded server<br/>(Tomcat/Jetty)"]
    Embedded --> Ready["App ready on :8080"]
```

## `@SpringBootApplication`
It is a meta-annotation combining:
```java
@Configuration
@EnableAutoConfiguration
@ComponentScan
```
```java
@SpringBootApplication
public class ShopApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShopApplication.class, args);
    }
}
```

## Starters
Starters bundle compatible dependencies.
| Starter | Provides |
|---------|----------|
| `spring-boot-starter-web` | Spring MVC, Jackson, embedded Tomcat |
| `spring-boot-starter-data-jpa` | Hibernate, Spring Data JPA |
| `spring-boot-starter-security` | Spring Security |
| `spring-boot-starter-validation` | Bean Validation (Hibernate Validator) |
| `spring-boot-starter-test` | JUnit, Mockito, AssertJ, MockMvc |
| `spring-boot-starter-actuator` | Health/metrics endpoints |
| `spring-boot-starter-data-redis` | Redis integration |

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```

## Auto-configuration
- Boot inspects the classpath and applies conditional configuration.
- `@ConditionalOnClass`, `@ConditionalOnMissingBean`,
  `@ConditionalOnProperty`.
- Auto-config classes are listed in
  `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`.

```mermaid
flowchart TD
    Classpath["Classpath: H2 + JPA"] --> A["DataSourceAutoConfiguration"]
    A --> B["H2 in-memory DataSource"]
    Classpath --> C["JpaRepositoriesAutoConfiguration"]
    C --> D["Repositories created automatically"]
```

### Excluding auto-configuration
```java
@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
```

## `application.yml` / `application.properties`
```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/shop
    username: root
    password: secret
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true

logging:
  level:
    com.shop: DEBUG
```

## Externalized configuration order
1. Command-line args
2. `application-{profile}.yml`
3. `application.yml`
4. Environment variables
5. Defaults

Env var mapping: `SPRING_DATASOURCE_URL` → `spring.datasource.url`.

## `@ConfigurationProperties`
Type-safe configuration binding.
```java
@ConfigurationProperties(prefix = "app.mail")
public record MailProperties(String host, int port, String from) {}
```
```yaml
app:
  mail:
    host: smtp.example.com
    port: 587
    from: no-reply@example.com
```
Enable with `@EnableConfigurationProperties(MailProperties.class)` or
`@ConfigurationPropertiesScan`.

## Dev tools
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <optional>true</optional>
</dependency>
```
- Auto-restart on change, LiveReload, better defaults.

## Running & packaging
```bash
mvn spring-boot:run
mvn clean package          # produces an executable jar
java -jar target/shop-1.0.0.jar
```

## Executable jar structure
```mermaid
flowchart TD
    Jar["shop.jar"] --> Boot["BOOT-INF/classes (app)"]
    Jar --> Lib["BOOT-INF/lib (deps)"]
    Jar --> Launcher["org.springframework.boot.loader.JarLauncher"]
```

## Common Pitfalls
- Placing the main class in a sub-package (narrow component scan).
- Relying on `ddl-auto=update` in production.
- Hardcoding secrets in `application.yml` (use env/secret manager).
- Adding starters that conflict (multiple logging frameworks).
- Assuming auto-config always applies — check conditions (`--debug`).

## Revision Points
1. `@SpringBootApplication` = config + scan + auto-config.
2. Starters bundle dependencies.
3. Auto-configuration is conditional on classpath/properties.
4. Externalize config; use profiles.
5. Executable jar has embedded server.

## Practice Exercises

1. **Basic — Boot a web app.** Create a Spring Boot app with `spring-boot-starter-web` and a controller that serves `GET /api/hello` returning `"Hello, Boot"`.
   ```bash
   curl http://localhost:8080/api/hello
   ```
   Expected output: `Hello, Boot` (served by embedded Tomcat on port 8080).

2. **Intermediate — Type-safe config.** Add `app.mail.host=smtp.local` and `app.mail.port=587` to `application.yml`, bind them with `@ConfigurationProperties(prefix="app.mail")` record `MailProperties`, and expose `GET /api/mail-config`. Expected: `{"host":"smtp.local","port":587}`.

3. **Challenge — Profile-specific port & property.** Configure `application-dev.yml` with `server.port=9090` and `app.feature.banner=true`. Run with `--spring.profiles.active=dev` and read the property in a `CommandLineRunner` that logs it. Expected: app starts on `:9090` and logs `banner=true`.
