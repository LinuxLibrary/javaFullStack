# 35 - Serialization — Practice

Source: [35 - Serialization](../../coreJava/notes/35-serialization.md)

## Practice Exercises

1. **Basic — Round-trip a `Serializable`.** Serialize a `User implements Serializable` (`name`, `age`) via `ObjectOutputStream`, then reconstruct via `ObjectInputStream`. Expected output: `User{name='Arjun', age=25}`.
2. **Intermediate — `transient` password.** Add `private transient String password`, serialize and deserialize, then print the field. Expected: `password=null` (not persisted).
3. **Challenge — Filtered deserialization.** Configure an `ObjectInputFilter` permitting only `com.example.User` before reading `user.ser`. Expected: `allowed User`; a disallowed class throws `InvalidClassException`.
