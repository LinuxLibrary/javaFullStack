# 34 - Java I/O (Streams, Files, Readers/Writers)

## Overview
Java I/O is organized around two hierarchies: **byte streams** (`InputStream` /
`OutputStream`) and **character streams** (`Reader` / `Writer`). `java.nio.file`
(Java 7+) adds the modern `Files`/`Path` API. Understanding the hierarchy and
buffering is essential for efficient file handling.

## Why it matters
- Read/write files, config, logs, CSV, uploads.
- Network and servlet I/O is built on streams.
- Buffering and try-with-resources prevent performance issues and leaks.

## Diagram — I/O hierarchy
```mermaid
flowchart TD
    IO[I/O] --> Byte[Byte Streams]
    IO --> Char[Character Streams]
    Byte --> IS[InputStream]
    Byte --> OS[OutputStream]
    IS --> FIS[FileInputStream]
    IS --> BIS[BufferedInputStream]
    OS --> FOS[FileOutputStream]
    OS --> BOS[BufferedOutputStream]
    Char --> R[Reader]
    Char --> W[Writer]
    R --> FR[FileReader]
    R --> BR[BufferedReader]
    W --> FW[FileWriter]
    W --> BW[BufferedWriter]
    IO --> NIO["java.nio.file (Files, Path, Paths)"]
```

## Byte vs character streams
- **Byte streams** handle raw binary (images, PDFs, serialized data).
- **Character streams** handle text with a charset (UTF-8), handling encoding.

## Reading a text file
```java
// Modern (Java 7+): read all lines
List<String> lines = Files.readAllLines(Path.of("data.txt"));

// Modern: read entire file as String
String content = Files.readString(Path.of("data.txt"));

// Streaming line by line (memory friendly)
try (BufferedReader br = Files.newBufferedReader(Path.of("data.txt"))) {
    String line;
    while ((line = br.readLine()) != null) {
        System.out.println(line);
    }
}
```

## Writing a text file
```java
Files.writeString(Path.of("out.txt"), "Hello\n", StandardOpenOption.CREATE,
                  StandardOpenOption.APPEND);

try (BufferedWriter bw = Files.newBufferedWriter(Path.of("out.txt"))) {
    bw.write("line 1");
    bw.newLine();
    bw.write("line 2");
}
```

## Copying a binary file
```java
try (InputStream in = new FileInputStream("in.png");
     OutputStream out = new FileOutputStream("out.png")) {
    in.transferTo(out);   // Java 9+
}
```

## Decorator pattern (why streams wrap)
```mermaid
flowchart LR
    F["FileInputStream (bytes)"] --> B["BufferedInputStream (buffer)"] --> D["DataInputStream (primitives)"]
```
Each wrapper adds behavior — this is the **Decorator** design pattern.

## `java.nio.file` essentials
```java
Path p = Path.of("dir", "file.txt");
Files.exists(p);
Files.createDirectories(Path.of("a/b/c"));
Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
Files.move(src, dst);
Files.deleteIfExists(p);
try (Stream<Path> stream = Files.list(Path.of("."))) {
    stream.filter(Files::isRegularFile).forEach(System.out::println);
}
```

## Serialization (brief)
```java
class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
}
try (ObjectOutputStream oos =
         new ObjectOutputStream(new FileOutputStream("user.ser"))) {
    oos.writeObject(new User("Arjun"));
}
```
- See [35 - Serialization](35-serialization.md) for details.

## Common Pitfalls
- Not closing streams (use try-with-resources).
- Mixing byte and character streams without charset handling → mojibake.
- Using `FileInputStream` for text (platform default encoding issues).
- Reading huge files with `readAllLines` → `OutOfMemoryError`.
- Forgetting `flush()` on buffered writers.

## Revision Points
1. Byte streams = binary; character streams = text.
2. Wrap streams with buffers for performance.
3. Use `Files`/`Path` for modern file operations.
4. Always use try-with-resources.
5. Specify charsets explicitly (`StandardCharsets.UTF_8`).

## Practice Exercises

1. **Basic — Append and read back.** Use `Files.writeString` with `StandardOpenOption.CREATE` and `APPEND` to add `"started"` to `app.log` twice, then `Files.readString` it. Expected output: `started\nstarted\n` (two lines).
2. **Intermediate — Count non-blank lines.** Stream `data.txt` with `Files.newBufferedReader` and count non-blank lines via `readLine()`. Input: 3 lines, one blank. Expected: `non-blank lines: 2`.
3. **Challenge — Binary copy.** Copy `in.png` to `out.png` using `FileInputStream`/`FileOutputStream` and `InputStream.transferTo` (Java 9+), then compare sizes. Expected: `copied 48213 bytes` where both sizes match.
