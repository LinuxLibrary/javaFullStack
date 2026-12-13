# 05 - JUnit, Testing & Logging

## Overview
Automated tests protect behavior as code evolves. **JUnit 5** is the standard
Java testing framework; **Mockito** isolates dependencies; **SLF4J + Logback**
provide structured logging. Tests + logs are the backbone of maintainable
applications.

## Why it matters
- Tests catch regressions early and enable safe refactoring.
- Logging is how you debug production (you cannot attach a debugger).
- CI/CD pipelines rely on automated tests.

## Diagram — Test pyramid
```mermaid
flowchart TB
    E2E["End-to-End (few, slow)"] --> Integration["Integration (medium)"]
    Integration --> Unit["Unit tests (many, fast)"]
```

## JUnit 5 basics
```java
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CalculatorTest {

    private Calculator calc;

    @BeforeEach
    void setUp() { calc = new Calculator(); }

    @Test
    void addsTwoNumbers() {
        assertEquals(5, calc.add(2, 3));
    }

    @Test
    void throwsOnDivideByZero() {
        assertThrows(ArithmeticException.class,
                     () -> calc.divide(1, 0));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3})
    void isPositive(int n) {
        assertTrue(n > 0);
    }
}
```

## JUnit 5 annotations
| Annotation | Purpose |
|------------|---------|
| `@Test` | Test method |
| `@BeforeEach` / `@AfterEach` | Per-test setup/teardown |
| `@BeforeAll` / `@AfterAll` | Once per class (static) |
| `@Disabled` | Skip test |
| `@DisplayName` | Human-readable name |
| `@ParameterizedTest` | Run with multiple inputs |
| `@Nested` | Group tests |
| `@Tag` | Filter/group tests |

## Assertions
```java
assertEquals(expected, actual);
assertNotEquals(a, b);
assertTrue(condition);
assertNull(obj);
assertSame(expected, actual);      // reference
assertIterableEquals(list1, list2);
assertAll(
    () -> assertEquals(1, x),
    () -> assertEquals(2, y)
);
```

## Mockito
```java
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository repo;
    @InjectMocks UserService service;

    @Test
    void findsUser() {
        when(repo.findById(1L)).thenReturn(new User("Arjun"));

        User u = service.get(1L);

        assertEquals("Arjun", u.name());
        verify(repo).findById(1L);
    }
}
```

### Mockito essentials
| Method | Purpose |
|--------|---------|
| `when(...).thenReturn(...)` | Stub a call |
| `when(...).thenThrow(...)` | Stub an exception |
| `verify(mock).method()` | Verify invocation |
| `verify(mock, times(2))` | Verify count |
| `any()`, `eq()`, `argThat()` | Argument matchers |
| `doNothing().when(mock)` | Void methods |

## Test categories
| Type | Scope | Speed |
|------|-------|-------|
| Unit | Single class, mocked deps | ms |
| Integration | DB/web/Spring context | seconds |
| E2E | Full system | minutes |

## Logging with SLF4J
```java
private static final Logger log =
        LoggerFactory.getLogger(UserService.class);

log.trace("Entering get({})", id);
log.debug("Cache hit for {}", id);
log.info("User {} fetched", id);
log.warn("Retrying after {}", error);
log.error("Failed to fetch user {}", id, exception);
```

### Log levels
| Level | Use |
|-------|-----|
| TRACE | Very detailed debugging |
| DEBUG | Diagnostic info |
| INFO | Normal lifecycle events |
| WARN | Recoverable problems |
| ERROR | Failures needing attention |

## Logback configuration (`logback-spring.xml`)
```xml
<configuration>
    <appender name="CONSOLE"
              class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{HH:mm:ss} %-5level [%thread] %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
    </root>
</configuration>
```

## Logging best practices
- Log at boundaries (controllers, external calls), not every line.
- Use parameterized messages (`{}`) — avoids string concatenation cost.
- Never log secrets, passwords, tokens, or full PII.
- Log context (IDs), not entire objects.
- One log per exception at the handling boundary; do not double-log.
- Use correlation IDs (MDC) for request tracing.

## Common Pitfalls
- Testing implementation details instead of behavior.
- Mocking everything — hides integration bugs.
- `Thread.sleep` in tests (flaky) — use Awaitility.
- Logging in a hot loop without level checks.
- Concatenating log strings (`"x " + y`) instead of `{}`.
- Catching exceptions and logging then rethrowing (duplicate logs).

## Revision Points
1. JUnit 5 = `@Test`, lifecycle hooks, assertions, parameterized tests.
2. Mockito isolates collaborators.
3. Test pyramid: many unit, fewer integration, few E2E.
4. SLF4J is the facade; Logback/Log4j2 the implementation.
5. Log with context, parameters, and without secrets.

## Practice Exercises

1. **Basic — Test Calculator.** Write `CalculatorTest` with `@BeforeEach`, one `assertEquals(5, add(2,3))`, and `assertThrows(ArithmeticException.class, ...)` for divide by zero. Expected: all tests green.
2. **Intermediate — Mock the repository.** With `@ExtendWith(MockitoExtension.class)`, stub `repo.findById(1L)` to return `new User("Arjun")`, call the service, and `verify(repo).findById(1L)`. Expected: `"Arjun"` and verification passes.
3. **Challenge — Parameterized + logging.** Add `@ParameterizedTest @CsvSource` cases for add/sub/mul and assert each result; log results with `log.info("{} {} = {}", ...)`. Expected: every case passes and no string concatenation appears in logs.
