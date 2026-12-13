# 04 - Maven Build Tool — Practice

Source: [04 - Maven Build Tool](../../advancedJava/notes/04-maven.md)

## Practice Exercises

1. **Basic — Test-scope dependency.** Add `com.h2database:h2` with `<scope>test</scope>` and run `mvn test`. Expected: H2 is on the test classpath but not packaged in the jar.
2. **Intermediate — Exclude a transitive dep.** Exclude `commons-logging` from one dependency, then run `mvn dependency:tree`. Expected: `commons-logging` no longer appears under that branch.
3. **Challenge — Prod profile + version pin.** Add a `prod` profile activated by `-Pprod`, and pin `jackson-databind` to `2.17.0` in `dependencyManagement`. Expected: `mvn package -Pprod` builds with Jackson 2.17.0.
