# 48 - Reflection & Annotations — Practice

Source: [48 - Reflection & Annotations](../../coreJava/notes/48-reflection-annotations.md)

## Practice Exercises

1. **Basic — Inspect a class.** Use `Class.forName("java.lang.String")` and `getDeclaredMethods()` to count methods whose name starts with `"is"`. Expected output: a positive count, e.g. `String 'is' methods: 6`.
2. **Intermediate — Runtime annotation.** Define `@Retention(RUNTIME) @Target(TYPE) @interface Audited { String value(); }`, annotate a class, then read it via `isAnnotationPresent`/`getAnnotation`. Expected: prints the annotation's `value()`.
3. **Challenge — Invoke reflectively.** Fetch a public method with `getMethod` and call `invoke` on an instance, surfacing `InvocationTargetException` causes. Expected: correct result for a valid call; wrapped cause when the method throws.
