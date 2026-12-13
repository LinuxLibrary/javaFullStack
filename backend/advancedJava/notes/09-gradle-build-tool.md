# 09 - Gradle Build Tool

## Overview
**Gradle** is a build-automation tool used widely in Android and modern Java
projects. Unlike Maven's XML, Gradle uses a **Groovy** or **Kotlin DSL** build
script, supports **incremental builds**, a **build cache**, and a powerful
**plugin/task** model. This note covers the project layout, build scripts,
dependency management, tasks, plugins, and how it compares with Maven.

## Why it matters
- It's the default for Android and many Spring Boot/Kotlin projects.
- Faster incremental builds and the build cache beat Maven for large projects.
- Understanding tasks/plugins unlocks custom build logic.

---

## Project layout
```text
project/
  build.gradle.kts        # build script (Kotlin DSL)
  settings.gradle.kts     # project name + included modules
  gradle.properties       # build-wide properties
  gradlew / gradlew.bat   # wrapper (pin Gradle version)
  src/
    main/java
    main/resources
    test/java
    test/resources
```
Always commit the **wrapper** so everyone uses the same Gradle version.

---

## Minimal build script (Kotlin DSL)
```kotlin
plugins {
    java
    id("org.springframework.boot") version "3.2.0"
    id("io.spring.dependency-management") version "1.1.4"
}

group = "com.example"
version = "0.0.1"

java {
    toolchain { languageVersion = JavaLanguageVersion.of(21) }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    runtimeOnly("com.mysql:mysql-connector-j")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}
```

### Groovy DSL equivalent
```groovy
plugins { id 'java' }
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
```

---

## Dependency configurations
| Configuration | Meaning |
|---------------|---------|
| `implementation` | compile + runtime, not exposed to consumers |
| `api` | exposed transitively (library modules) |
| `compileOnly` | compile only (e.g. Lombok, provided servlet API) |
| `annotationProcessor` | compile-time processors (Lombok, MapStruct) |
| `runtimeOnly` | runtime only (JDBC drivers) |
| `testImplementation` | test compile + runtime |
| `testRuntimeOnly` | test runtime only |

```mermaid
flowchart LR
    Impl["implementation"] --> App["app compile + runtime"]
    Comp["compileOnly"] --> C["compile only, not packaged"]
    Runtime["runtimeOnly"] --> R["runtime, not compile"]
    Test["testImplementation"] --> T["test scope"]
```

### BOM / platform (version alignment)
```kotlin
dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:3.2.0"))
    implementation("org.springframework.boot:spring-boot-starter-web") // no version
}
```

---

## The task model
Everything is a **task**. Common tasks:
| Task | Action |
|------|--------|
| `build` | assemble + check |
| `assemble` | produce artifacts (jar) |
| `compileJava` | compile main sources |
| `test` | run tests |
| `bootRun` | run Spring Boot app |
| `bootJar` | build executable jar |
| `clean` | delete build/ |
| `dependencies` | print dependency tree |
| `tasks` | list tasks |

```bash
./gradlew build
./gradlew test --tests "com.example.UserTest"
./gradlew bootRun
./gradlew dependencies
./gradlew clean build -x test    # skip tests
```

```mermaid
flowchart LR
    Clean["clean"] --> Compile["compileJava"] --> Test["test"] --> Jar["jar / bootJar"] --> Build["build"]
```

### Custom task
```kotlin
tasks.register("printVersion") {
    doLast { println("Version: ${project.version}") }
}
```

---

## Plugins
Plugins add tasks, configurations, and conventions:
- `java`, `java-library` — compilation/testing.
- `application` — runnable app + `run` task, distribution.
- `org.springframework.boot` — fat jar, `bootRun`.
- `maven-publish` — publish artifacts.
- `jacoco` — code coverage.
- `checkstyle`, `spotbugs` — static analysis.

```kotlin
plugins {
    application
    jacoco
}
application { mainClass = "com.example.App" }
```

---

## Multi-module builds
`settings.gradle.kts`:
```kotlin
rootProject.name = "shop"
include("api", "service", "data")
```
`service/build.gradle.kts`:
```kotlin
dependencies {
    implementation(project(":data"))   // inter-module dependency
}
```

```mermaid
flowchart TD
    Root["root"] --> API["api"] --> Service["service"] --> Data["data"]
    API --> Service
```

---

## Wrapper commands
```bash
gradle wrapper --gradle-version 8.5   # generate/upgrade wrapper once
./gradlew build                        # use wrapper thereafter
./gradlew --refresh-dependencies       # re-resolve
./gradlew --offline                    # no network
```

---

## Maven vs Gradle
| Aspect | Maven | Gradle |
|--------|-------|--------|
| Script | XML (`pom.xml`) | Groovy/Kotlin DSL |
| Model | convention, rigid lifecycle | task graph, flexible |
| Speed | slower, no incremental cache by default | incremental + build cache |
| Learning curve | simpler, verbose | steeper, powerful |
| Ecosystem | very mature | strong (Android, Spring) |
| Best for | standard Java apps | large/custom/Android builds |

---

## Best practices
- Use the **wrapper** and pin versions in `gradle/libs.versions.toml`
  (version catalog) for multi-module projects.
- Prefer `implementation` over `api` to limit transitive exposure.
- Use `platform()`/BOMs to align dependency versions.
- Configure the Java **toolchain** for reproducible builds.
- Enable the **build cache** and parallel execution for CI speed.
- Keep `build/` and `.gradle/` out of version control.

## Common Pitfalls
- Not committing the wrapper → version drift across machines.
- Using `api` everywhere bloating downstream consumers' compile classpath.
- Version conflicts without a BOM.
- Mixing Groovy and Kotlin DSL in confusing ways.
- Running `gradle` instead of `./gradlew` (uses an unintended version).
- Ignoring the build cache in CI (slow builds).
- Annotation processors (Lombok, MapStruct) missing from `annotationProcessor`.

## Revision Points
1. Gradle uses a task graph; scripts in Groovy or Kotlin DSL.
2. Configurations (`implementation`, `api`, `compileOnly`, `runtimeOnly`)
   control dependency scope.
3. Use BOMs/`platform()` to align versions.
4. The wrapper pins Gradle version — commit it and use `./gradlew`.
5. Multi-module via `settings.gradle.kts` `include(...)`.
6. Gradle is faster/flexible; Maven is simpler/rigid.

## Practice Exercises

1. **Basic — Kotlin DSL project.** Write `build.gradle.kts` with the `java` plugin, a Java 21 toolchain, `mavenCentral()`, and the JUnit 5 dependency. Expected: `./gradlew build` succeeds.
2. **Intermediate — Custom task.** Register `printVersion` that prints `project.version`, then run `./gradlew printVersion`. Expected output: `Version: 0.0.1`.
3. **Challenge — Multi-module build.** Create `api` and `service` modules, `include(...)` both in `settings.gradle.kts`, and add `implementation(project(":api"))` in `service`. Expected: `./gradlew :service:build` compiles both and packages `service`.
