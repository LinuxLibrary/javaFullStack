# 08 - JSON Processing (Jackson & friends) — Practice

Source: [08 - JSON Processing (Jackson & friends)](../../advancedJava/notes/08-json-processing.md)

## Practice Exercises

1. **Basic — Serialize a record.** With `record User(long id, String name, String email)`, call `mapper.writeValueAsString(new User(1,"Arjun","a@x.com"))`. Expected: `{"id":1,"name":"Arjun","email":"a@x.com"}`.
2. **Intermediate — Hide and tolerate.** Mark `password` `WRITE_ONLY` and set `FAIL_ON_UNKNOWN_PROPERTIES=false`; parse `{"id":2,"name":"Mia","password":"s3cret","extra":1}`. Expected: an object whose serialized form omits `password` and `extra`.
3. **Challenge — Polymorphic payment.** Using `@JsonTypeInfo(property="type")` with subtypes `card`/`upi`, parse `{"type":"upi","vpa":"x@y"}`. Expected: a `Upi` instance; an unknown `type` fails with a clear error.
