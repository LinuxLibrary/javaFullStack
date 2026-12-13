# 22 - StringBuilder and StringBuffer — Practice

Source: [22 - StringBuilder and StringBuffer](../../coreJava/notes/22-stringbuilder-stringbuffer.md)

## Practice Exercises

1. **Basic — Build a sentence with append.** Use a `StringBuilder` to append `"Hello"`, a space, `"Java"`, and `"!"`, then print its `length()` and `toString()`. Expected output: `length=11`, `Hello Java!`.
2. **Intermediate — Reverse words in place.** Given `"one two three"`, use `StringBuilder` to reverse the whole string, then reverse each word back to produce `"three two one"` (hint: reverse full buffer, then reverse each word segment). Expected: `three two one`.
3. **Challenge — Efficient CSV builder.** Build a CSV row for 5 products `[("Pen",10),("Book",45),("Bag",399),("Cap",150),("Mug",120)]` using a single `StringBuilder` (no `+` in loop) in the format `Pen:10,Book:45,...`. Also demonstrate `insert(0,"Items: ")` and `deleteCharAt` to remove the trailing comma. Expected: `Items: Pen:10,Book:45,Bag:399,Cap:150,Mug:120`.
