# 04 - Maven Build Tool

## Overview
Apache Maven is a build and dependency-management tool based on a **Project
Object Model (POM)**. It standardizes project layout, builds, testing, and
packaging through a declarative lifecycle.

## Why it matters
- Almost all Java/Spring projects use Maven or Gradle.
- Declarative dependencies replace manual JAR downloads.
- The lifecycle and profiles support CI/CD.
- Transitive dependency resolution is essential to understand.

## Diagram — Maven lifecycle
```mermaid
flowchart LR
    Validate --> Compile --> Test --> Package --> Verify --> Install --> Deploy
```

## Standard directory layout
```
project/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/        (source)
    │   └── resources/   (properties, XML)
    └── test/
        ├── java/        (tests)
        └── resources/   (test config)
```

## Minimal `pom.xml`
```xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example</groupId>
    <artifactId>shop</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>

    <properties>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
            <version>3.3.0</version>
        </dependency>
    </dependencies>
</project>
```

## Coordinates
`groupId:artifactId:version` uniquely identifies an artifact.
```
org.springframework.boot:spring-boot-starter-web:3.3.0
```

## Dependency scopes
| Scope | Available at compile | Runtime | Test | Packaged |
|-------|----------------------|---------|------|----------|
| `compile` (default) | ✅ | ✅ | ✅ | ✅ |
| `provided` | ✅ | ❌ | ✅ | ❌ |
| `runtime` | ❌ | ✅ | ✅ | ✅ |
| `test` | ❌ | ❌ | ✅ | ❌ |
| `system` | ✅ | ✅ | ✅ | ❌ (avoid) |

## Transitive dependencies
Maven downloads dependencies of dependencies. Use `dependency:tree` to inspect.
```bash
mvn dependency:tree
```
Exclusions:
```xml
<dependency>
    <groupId>com.x</groupId>
    <artifactId>lib</artifactId>
    <version>1.0</version>
    <exclusions>
        <exclusion>
            <groupId>commons-logging</groupId>
            <artifactId>commons-logging</artifactId>
        </exclusion>
    </exclusions>
</dependency>
```

## Version conflict resolution
Nearest-wins in the dependency tree; use `dependencyManagement` to force a
version.
```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
            <version>2.17.0</version>
        </dependency>
    </dependencies>
</dependencyManagement>
```

## Common commands
```bash
mvn clean            # delete target/
mvn compile          # compile main
mvn test             # run tests
mvn package          # build jar/war
mvn install          # install to local ~/.m2
mvn deploy           # upload to remote repo
mvn spring-boot:run  # run Spring Boot app
mvn dependency:tree
mvn versions:display-dependency-updates
mvn -DskipTests package
```

## Repositories
```mermaid
flowchart LR
    Maven[Maven] --> Local["Local ~/.m2"]
    Local -->|miss| Central["Maven Central"]
    Local -->|miss| Company["Company Nexus/Artifactory"]
    Central --> Local
    Company --> Local
```

## Plugins
```xml
<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-surefire-plugin</artifactId>
            <version>3.2.5</version>
        </plugin>
    </plugins>
</build>
```
- `compiler`, `surefire` (tests), `jar`/`war`, `shade`, `spring-boot`.

## Profiles (environment-specific builds)
```xml
<profiles>
    <profile>
        <id>dev</id>
        <properties><env>dev</env></properties>
    </profile>
    <profile>
        <id>prod</id>
        <properties><env>prod</env></properties>
    </profile>
</profiles>
```
```bash
mvn package -Pprod
```

## Multi-module projects
```mermaid
flowchart TD
    Parent[parent pom] --> Web[web module]
    Parent --> Service[service module]
    Parent --> Dao[dao module]
    Service --> Dao
    Web --> Service
```

## Maven vs Gradle
| Aspect | Maven | Gradle |
|--------|-------|--------|
| Config | XML (POM) | Groovy/Kotlin DSL |
| Convention | Strong | Flexible |
| Speed | Slower | Faster (incremental) |
| Learning curve | Simpler | Steeper |

## Common Pitfalls
- `SNAPSHOT` versions in production.
- Not pinning versions → non-reproducible builds.
- Scope mistakes (e.g., `test` dependency used in main code).
- Committing the `~/.m2` cache or `target/`.
- Ignoring `dependency:tree` conflicts.

## Revision Points
1. Maven = POM + lifecycle + repositories.
2. Coordinates: groupId:artifactId:version.
3. Scopes control compile/runtime/test availability.
4. `dependencyManagement` resolves version conflicts.
5. `mvn clean package` is the everyday build.

## Practice Exercises

1. **Basic — Test-scope dependency.** Add `com.h2database:h2` with `<scope>test</scope>` and run `mvn test`. Expected: H2 is on the test classpath but not packaged in the jar.
2. **Intermediate — Exclude a transitive dep.** Exclude `commons-logging` from one dependency, then run `mvn dependency:tree`. Expected: `commons-logging` no longer appears under that branch.
3. **Challenge — Prod profile + version pin.** Add a `prod` profile activated by `-Pprod`, and pin `jackson-databind` to `2.17.0` in `dependencyManagement`. Expected: `mvn package -Pprod` builds with Jackson 2.17.0.
