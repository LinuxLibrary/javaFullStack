# 22 - StringBuilder and StringBuffer

## Overview
`StringBuilder` and `StringBuffer` are **mutable** sequences of characters.
They let you build and modify strings in place, avoiding the cost of creating a
new `String` for every concatenation.

## Why it matters
- String concatenation inside a loop is O(n²) because each `+` allocates a new
  immutable `String`.
- Builders give amortized O(n) appends, which is critical for logging,
  reporting, SQL construction, and parsers.

## Key Concepts
| Class | Mutable | Thread-safe | Speed |
|-------|---------|-------------|-------|
| `String` | No | Yes (immutable) | Slow for mutation |
| `StringBuilder` | Yes | No | Fast |
| `StringBuffer` | Yes | Yes (synchronized) | Slower |

- Both extend `AbstractStringBuilder` (package-private).
- Default capacity is 16; capacity grows automatically (`old*2 + 2`).
- Common methods: `append`, `insert`, `replace`, `delete`, `deleteCharAt`,
  `reverse`, `setCharAt`, `length`, `toString`.

## Diagram — Why concatenation is expensive
```mermaid
flowchart LR
    subgraph Loop["loop: result = result + item"]
        A["\"a\""] --> B["\"ab\""] --> C["\"abc\""] --> D["\"abcd\""]
    end
    subgraph Builder["StringBuilder.append"]
        X["[ a b c d ]"] --> X2["one backing array reused"]
    end
```

## Example
```java
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 5; i++) {
    sb.append(i).append(',');
}
System.out.println(sb);          // 0,1,2,3,4,
sb.reverse();
System.out.println(sb);          // ,4,3,2,1,0
sb.insert(0, "Nums: ");
sb.deleteCharAt(sb.length() - 1);
System.out.println(sb);          // Nums: ,4,3,2,1,0
```

### Capacity growth
```java
StringBuilder sb = new StringBuilder(4);
System.out.println(sb.capacity()); // 4
sb.append("abcdefgh");
System.out.println(sb.capacity()); // 12 (4*2+2 then 10*2+2...)
```

## When to use which
- **Single-threaded** text building → `StringBuilder`.
- **Shared across threads** without external synchronization → `StringBuffer`
  (rare; usually prefer a builder per thread).
- Java 9+ uses `invokedynamic` (`StringConcatFactory`) for `+` compilation, but
  inside loops a builder is still the correct pattern.

## Common Pitfalls
- Using `==` on builder results — call `toString()` first, then `.equals()`.
- Forgetting performance: `String s += x` in a loop.
- Assuming `StringBuffer` is always better because it is synchronized — the lock
  overhead often hurts.

## Revision Points
1. Mutable vs immutable.
2. `StringBuilder` is the default choice for building strings.
3. Capacity grows dynamically; pre-size when the final length is known.
4. `toString()` produces an immutable snapshot.

## Practice Exercises

1. **Basic — Build a sentence with append.** Use a `StringBuilder` to append `"Hello"`, a space, `"Java"`, and `"!"`, then print its `length()` and `toString()`. Expected output: `length=11`, `Hello Java!`.
2. **Intermediate — Reverse words in place.** Given `"one two three"`, use `StringBuilder` to reverse the whole string, then reverse each word back to produce `"three two one"` (hint: reverse full buffer, then reverse each word segment). Expected: `three two one`.
3. **Challenge — Efficient CSV builder.** Build a CSV row for 5 products `[("Pen",10),("Book",45),("Bag",399),("Cap",150),("Mug",120)]` using a single `StringBuilder` (no `+` in loop) in the format `Pen:10,Book:45,...`. Also demonstrate `insert(0,"Items: ")` and `deleteCharAt` to remove the trailing comma. Expected: `Items: Pen:10,Book:45,Bag:399,Cap:150,Mug:120`.
