# 34 - Java I/O (Streams, Files, Readers/Writers) — Practice

Source: [34 - Java I/O (Streams, Files, Readers/Writers)](../../coreJava/notes/34-java-io.md)

## Practice Exercises

1. **Basic — Append and read back.** Use `Files.writeString` with `StandardOpenOption.CREATE` and `APPEND` to add `"started"` to `app.log` twice, then `Files.readString` it. Expected output: `started\nstarted\n` (two lines).
2. **Intermediate — Count non-blank lines.** Stream `data.txt` with `Files.newBufferedReader` and count non-blank lines via `readLine()`. Input: 3 lines, one blank. Expected: `non-blank lines: 2`.
3. **Challenge — Binary copy.** Copy `in.png` to `out.png` using `FileInputStream`/`FileOutputStream` and `InputStream.transferTo` (Java 9+), then compare sizes. Expected: `copied 48213 bytes` where both sizes match.
