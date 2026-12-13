# 09 - Gradle Build Tool — Practice

Source: [09 - Gradle Build Tool](../../advancedJava/notes/09-gradle-build-tool.md)

## Practice Exercises

1. **Basic — Kotlin DSL project.** Write `build.gradle.kts` with the `java` plugin, a Java 21 toolchain, `mavenCentral()`, and the JUnit 5 dependency. Expected: `./gradlew build` succeeds.
2. **Intermediate — Custom task.** Register `printVersion` that prints `project.version`, then run `./gradlew printVersion`. Expected output: `Version: 0.0.1`.
3. **Challenge — Multi-module build.** Create `api` and `service` modules, `include(...)` both in `settings.gradle.kts`, and add `implementation(project(":api"))` in `service`. Expected: `./gradlew :service:build` compiles both and packages `service`.
