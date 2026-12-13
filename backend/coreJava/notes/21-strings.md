# 21 - Strings in Java (Immutability & String Pool)

## Overview
`String` is one of the most-used classes in Java. It represents a sequence of
characters and is **immutable** — once created, its contents never change.
Understanding immutability and the string pool is essential for writing correct
and efficient code.

## Why it matters
- Strings are used everywhere: names, messages, JSON, SQL, config.
- Immutability makes strings safe to share between threads and across APIs.
- The **string pool** saves memory by reusing literals.
- Misunderstanding string identity (`==` vs `.equals()`) is a classic bug.

## Key Concepts
- `String` is `final`; every "modification" creates a **new** object.
- String **literals** are stored in a special memory region called the *string
  constant pool*.
- `new String("x")` forces a new heap object (avoid unless necessary).
- `==` compares references; `.equals()` compares characters.
- `equalsIgnoreCase`, `compareTo`, `charAt`, `substring`, `indexOf`, `split`,
  `replace`, `trim`, `strip` (Java 11), `repeat` (Java 11), `isBlank`.

## Diagram — String literals vs new String()
```mermaid
flowchart LR
    subgraph Pool["String Pool (heap, interned)"]
        A["\"hello\""]
    end
    subgraph Heap["Heap"]
        B["new String(\"hello\")"]
    end
    s1["String s1 = \"hello\""] --> A
    s2["String s2 = \"hello\""] --> A
    s3["String s3 = new String(\"hello\")"] --> B
    A -.->|"s1 == s2 is true"| A
    B -.->|"s3 == s1 is false; s3.equals(s1) is true"| A
```

## How immutability works internally
```java
public final class String {
    private final byte[] value;   // since Java 9 (compact strings)
    private int hash;             // cached hash value
}
```
- `value` is `private final`, so nothing can mutate the character array through
  the public API.
- `hashCode()` is computed lazily and cached, making strings great `HashMap`
  keys.
- Because the state cannot change, a `String` can be shared and safely cached.

## Common operations
```java
String s = "Java Full Stack";
System.out.println(s.length());        // 15
System.out.println(s.substring(5, 9)); // Full
System.out.println(s.contains("Stack")); // true
System.out.println(s.replace("Java", "Spring"));
System.out.println(String.join(",", "a", "b", "c")); // a,b,c
System.out.println("  x ".strip());    // x
System.out.println("=".repeat(10));    // ==========
```

### String comparison
```java
String a = "hello";
String b = new String("hello");
a == b            // false (different references)
a.equals(b)       // true  (same characters)
a == b.intern()   // true  (interned returns pooled reference)
```

## `String.format` and text blocks
```java
String msg = String.format("Hello %s, you are %d", "Arjun", 25);

String json = """
        {
          "name": "Arjun"
        }
        """; // Java 15+ text block
```

## Common Pitfalls
- Using `==` instead of `.equals()` for content comparison.
- Building strings with `+` inside loops → creates many objects (use
  `StringBuilder`).
- Assuming `substring` copies memory — modern Java still allocates a new string,
  but very old Java shared the backing array.
- Forgetting that `String` is immutable inside methods; reassigning a parameter
  does not affect the caller.

## Complexity
- `charAt`, `length`: O(1)
- `substring`, `concat`, `replace`: O(n)
- `indexOf`: O(n·m) worst case

## Revision Points
1. String is immutable and final.
2. Literals are interned in the string pool.
3. Prefer `.equals()` for value comparison.
4. Use `StringBuilder`/`StringBuffer` for heavy mutation.
5. `String` overrides `equals`, `hashCode`, `toString`.

## Practice Exercises

1. **Basic — Palindrome check with String methods.** Read a word like `"Level"` and check if it is a palindrome ignoring case (use `toLowerCase()`, `charAt()`, or `new StringBuilder(s).reverse()`). Expected output for `"Level"`: `true`.
2. **Intermediate — Word count and replace.** Given `String s = "Java is fun and Java is powerful";`, count how many times `"Java"` appears (use `indexOf` in a loop or `split`) and produce a new string replacing `"Java"` with `"Python"`. Expected: `count=2`, `Python is fun and Python is powerful`.
3. **Challenge — Parse CSV line.** Given `String line = "  Arjun, 25, Bengaluru  ";`, trim it, split by `","`, trim each token, and build a formatted string using `String.format("Name=%s|Age=%d|City=%s", ...)`. Parse age with `Integer.parseInt`. Expected output: `Name=Arjun|Age=25|City=Bengaluru`.
