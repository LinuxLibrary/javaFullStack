# 49 - NIO, Files & Networking

## Overview
Java's original I/O (`java.io`) is stream-based and blocking. **NIO.2**
(`java.nio.file`, Java 7+) adds a modern, path-based file API and non-blocking
channels. This note covers `Path`/`Files`, buffered reads/writes, directory
walking, the `HttpClient` (Java 11), and socket/HTTP basics. For thread-per-request
servers, virtual threads (Java 21) make blocking I/O practical again.

## Why it matters
- Every backend reads config, logs, uploads, and calls other services.
- Modern `Files`/`Path` replace fragile `File` + streams code.
- `HttpClient` is the built-in way to call REST APIs without external libs.

---

## `java.io` vs `java.nio.file`
| Aspect | `java.io` | `java.nio.file` |
|--------|-----------|-----------------|
| Abstraction | streams | paths + channels |
| API style | decorators (`BufferedReader`) | static `Files` helpers |
| Blocking | always | channels can be non-blocking |
| Errors | `IOException` | `IOException` (rich cause) |
| Charset | easy to forget | explicit `Charset` |

---

## Paths
```java
Path p = Path.of("data", "users.csv");        // relative
Path abs = Path.of("/var/app/config.yml");     // absolute
Path home = Path.of(System.getProperty("user.home"));

p.getFileName();     // users.csv
p.getParent();       // data
p.toAbsolutePath();
p.normalize();       // remove . and ..
p.resolve("x.txt");  // data/users.csv/x.txt
Path.of("a").relativize(Path.of("a/b/c")); // b/c
```

---

## Reading & writing files
```java
// Whole file (small files only)
String text = Files.readString(Path.of("notes.txt"));
List<String> lines = Files.readAllLines(Path.of("list.txt"));
byte[] bytes = Files.readAllBytes(Path.of("img.png"));

// Write
Files.writeString(Path.of("out.txt"), "hello");
Files.write(Path.of("out.bin"), bytes);

// For large files: stream line by line
try (var reader = Files.newBufferedReader(Path.of("big.log"))) {
    String line;
    while ((line = reader.readLine()) != null) {
        process(line);
    }
}

try (var writer = Files.newBufferedWriter(Path.of("out.txt"))) {
    writer.write("line");
    writer.newLine();
}
```
`Files.*` throws `IOException` (checked) — try-with-resources auto-closes.

```mermaid
flowchart LR
    Small["Small file<br/>< 10MB"] --> Whole["Files.readString / readAllBytes"]
    Large["Large file"] --> Stream["newBufferedReader / Files.lines"]
    Stream --> Try["try-with-resources"]
```

### `Files.lines` (lazy stream)
```java
long errors = Files.lines(Path.of("app.log"))
    .filter(l -> l.contains("ERROR"))
    .count();
```
The stream must be used inside try-with-resources (it holds an open file).

---

## Directory operations
```java
Files.exists(path);
Files.isDirectory(path);
Files.createDirectories(Path.of("a/b/c"));   // mkdir -p
Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
Files.move(src, dst, StandardCopyOption.ATOMIC_MOVE);
Files.deleteIfExists(path);
Files.list(dir);           // lazy stream of direct entries
Files.walk(dir);           // recursive (depth-bounded optional)
Files.find(dir, 5, (p, a) -> p.toString().endsWith(".java"));
```

### Walking a tree
```java
try (var stream = Files.walk(Path.of("src"))) {
    stream.filter(p -> p.toString().endsWith(".java"))
          .forEach(System.out::println);
}
```

---

## Attributes & metadata
```java
Files.size(path);
Files.getLastModifiedTime(path);
Files.isReadable(path);
BasicFileAttributes a = Files.readAttributes(path, BasicFileAttributes.class);
a.isDirectory(); a.creationTime();
```

---

## `HttpClient` (Java 11+)
Built-in HTTP/1.1 + HTTP/2 client:
```java
HttpClient client = HttpClient.newBuilder()
    .version(HttpClient.Version.HTTP_2)
    .connectTimeout(Duration.ofSeconds(10))
    .build();

HttpRequest req = HttpRequest.newBuilder()
    .uri(URI.create("https://api.example.com/users"))
    .header("Accept", "application/json")
    .timeout(Duration.ofSeconds(5))
    .GET()
    .build();

HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
System.out.println(res.statusCode());
System.out.println(res.body());
```

### Async request
```java
client.sendAsync(req, HttpResponse.BodyHandlers.ofString())
      .thenApply(HttpResponse::body)
      .thenAccept(System.out::println);
```

### POST with JSON
```java
HttpRequest post = HttpRequest.newBuilder()
    .uri(URI.create("https://api.example.com/users"))
    .header("Content-Type", "application/json")
    .POST(HttpRequest.BodyPublishers.ofString("""
        {"name":"Alice"}
        """))
    .build();
```

```mermaid
sequenceDiagram
    participant App
    participant Client as HttpClient
    participant API as Remote API
    App->>Client: send(request)
    Client->>API: HTTP request
    API-->>Client: response (status + body)
    Client-->>App: HttpResponse<String>
```

---

## Sockets (TCP basics)
```java
// Server
try (ServerSocket server = new ServerSocket(8080)) {
    Socket s = server.accept();                 // blocks until a client connects
    var out = new PrintWriter(s.getOutputStream(), true);
    out.println("Hello client");
}

// Client
try (Socket s = new Socket("localhost", 8080)) {
    var in = new BufferedReader(new InputStreamReader(s.getInputStream()));
    System.out.println(in.readLine());
}
```
- Blocking sockets tie up a thread per connection.
- NIO `Selector` enables non-blocking multiplexing (complex; use a framework).
- **Virtual threads** (Java 21) let you keep the simple blocking model at scale.

---

## Blocking vs non-blocking vs virtual threads
```mermaid
flowchart TD
    Blocking["Blocking I/O<br/>thread waits"] --> VThread["Virtual threads (Java 21)<br/>cheap, many concurrent"]
    NIO["NIO channels + Selector<br/>non-blocking, event-driven"] --> Netty["Netty / frameworks"]
    VThread --> Simple["Simple code, scales"]
```
```java
// Virtual thread per request (conceptually)
Thread.ofVirtual().start(() -> handle(socket));
```

---

## Best practices
- Always specify a `Charset` (`StandardCharsets.UTF_8`) for text I/O.
- Use try-with-resources for every stream/channel.
- Prefer `Files.lines`/`newBufferedReader` for large files (don't load fully).
- Normalize and validate user-supplied paths (path traversal risk).
- Set timeouts on all network calls.
- Reuse a single `HttpClient` instance (it's thread-safe and holds connections).

## Common Pitfalls
- Reading huge files with `readAllBytes`/`readAllLines` → OOM.
- Forgetting to close streams (file handle leaks).
- Default charset differs per platform → garbled text; always set UTF-8.
- Creating a new `HttpClient` per request (loses pooling).
- Ignoring `IOException` causes (disk full, permissions).
- Path traversal via untrusted filenames (`../../etc/passwd`).
- Blocking the event loop with synchronous calls in reactive stacks.

## Revision Points
1. `Path` + `Files` is the modern file API; prefer it over `java.io.File`.
2. `Files.readString/writeString` for small; streaming for large files.
3. Use try-with-resources for streams, channels, and `Files.lines`.
4. `HttpClient` (Java 11) is the built-in HTTP client; reuse one instance.
5. Set connect/request timeouts on network calls.
6. Virtual threads make blocking I/O scale; NIO for event-driven servers.

## Practice Exercises

1. **Basic — Write and read a file.** Use `Files.writeString` to save `"hello"` to a temp file, then `Files.readString` to read it back. Expected output: `hello`.
2. **Intermediate — Count error lines.** Create `app.log` with three lines (two containing `ERROR`) and count matches with `Files.lines(...).filter(...).count()` in try-with-resources. Expected: `2`.
3. **Challenge — HTTP fetch to disk.** Call a JSON endpoint with a reused `HttpClient` (with timeouts), check `statusCode() == 200`, then `Files.writeString` the body to `response.json`. Expected: status `200` and a non-empty file.
