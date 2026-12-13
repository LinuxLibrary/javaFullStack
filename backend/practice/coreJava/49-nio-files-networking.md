# 49 - NIO, Files & Networking — Practice

Source: [49 - NIO, Files & Networking](../../coreJava/notes/49-nio-files-networking.md)

## Practice Exercises

1. **Basic — Write and read a file.** Use `Files.writeString` to save `"hello"` to a temp file, then `Files.readString` to read it back. Expected output: `hello`.
2. **Intermediate — Count error lines.** Create `app.log` with three lines (two containing `ERROR`) and count matches with `Files.lines(...).filter(...).count()` in try-with-resources. Expected: `2`.
3. **Challenge — HTTP fetch to disk.** Call a JSON endpoint with a reused `HttpClient` (with timeouts), check `statusCode() == 200`, then `Files.writeString` the body to `response.json`. Expected: status `200` and a non-empty file.
