# 05 - JUnit, Testing & Logging — Practice

Source: [05 - JUnit, Testing & Logging](../../advancedJava/notes/05-junit-testing-logging.md)

## Practice Exercises

1. **Basic — Test Calculator.** Write `CalculatorTest` with `@BeforeEach`, one `assertEquals(5, add(2,3))`, and `assertThrows(ArithmeticException.class, ...)` for divide by zero. Expected: all tests green.
2. **Intermediate — Mock the repository.** With `@ExtendWith(MockitoExtension.class)`, stub `repo.findById(1L)` to return `new User("Arjun")`, call the service, and `verify(repo).findById(1L)`. Expected: `"Arjun"` and verification passes.
3. **Challenge — Parameterized + logging.** Add `@ParameterizedTest @CsvSource` cases for add/sub/mul and assert each result; log results with `log.info("{} {} = {}", ...)`. Expected: every case passes and no string concatenation appears in logs.
