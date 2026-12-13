# 35 - Serialization

## Overview
Serialization converts an object into a byte stream so it can be persisted or
transferred; deserialization reconstructs the object. Java's built-in mechanism
uses `Serializable`, `ObjectOutputStream`, and `ObjectInputStream`.

## Why it matters
- Caching, sessions, RMI, and (historically) microservice payloads.
- Understanding it explains security concerns and versioning.
- Modern alternatives: JSON (Jackson), Protobuf, Avro.

## Key Concepts
- Implement `java.io.Serializable` (a **marker** interface, no methods).
- `serialVersionUID` guards version compatibility.
- `transient` fields are not serialized.
- `static` fields belong to the class, not the instance → not serialized.
- Non-serializable fields must be `transient` or the graph must be serializable.

## Diagram — Serialization flow
```mermaid
sequenceDiagram
    participant App
    participant OOS as ObjectOutputStream
    participant File
    participant OIS as ObjectInputStream
    App->>OOS: writeObject(user)
    OOS->>File: bytes (class metadata + fields)
    File->>OIS: bytes
    OIS->>App: readObject() → User
```

## Basic example
```java
class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private transient String password;   // not persisted
    private int age;

    // constructors, getters...
}

// Serialize
try (ObjectOutputStream oos =
         new ObjectOutputStream(new FileOutputStream("user.ser"))) {
    oos.writeObject(new User("Arjun", "secret", 25));
}

// Deserialize
try (ObjectInputStream ois =
         new ObjectInputStream(new FileInputStream("user.ser"))) {
    User u = (User) ois.readObject();
}
```

## serialVersionUID
- If not declared, the JVM computes one from the class structure.
- Any incompatible change (added/removed fields, changed types) breaks
  deserialization unless `serialVersionUID` matches.
- Always declare it explicitly when long-term compatibility matters.

## Customizing serialization
```java
private void writeObject(ObjectOutputStream out) throws IOException {
    out.defaultWriteObject();
    out.writeObject(encrypt(password));
}

private void readObject(ObjectInputStream in)
        throws IOException, ClassNotFoundException {
    in.defaultReadObject();
    this.password = decrypt((String) in.readObject());
}
```

## Inheritance and serialization
- A serializable subclass of a non-serializable superclass: the superclass must
  have an accessible no-arg constructor; its fields are **not** serialized
  (reinitialized by the constructor).

## Security warning
Deserializing untrusted data can execute arbitrary code (gadget chains).
Mitigations:
- Never deserialize untrusted bytes.
- Use `ObjectInputFilter` (Java 9+).
- Prefer JSON with an explicit schema.

## Common Pitfalls
- Forgetting `serialVersionUID` → `InvalidClassException`.
- Serializing non-serializable fields → `NotSerializableException`.
- Using serialization for long-term storage (fragile schema).
- Leaking secrets in serialized payloads (mark sensitive fields `transient`).
- Deserializing untrusted input.

## Revision Points
1. `Serializable` is a marker interface.
2. `serialVersionUID` controls compatibility.
3. `transient`/`static` are not serialized.
4. Custom serialization via `writeObject`/`readObject`.
5. Serialization is a security-sensitive feature.

## Practice Exercises

1. **Basic — Round-trip a `Serializable`.** Serialize a `User implements Serializable` (`name`, `age`) via `ObjectOutputStream`, then reconstruct via `ObjectInputStream`. Expected output: `User{name='Arjun', age=25}`.
2. **Intermediate — `transient` password.** Add `private transient String password`, serialize and deserialize, then print the field. Expected: `password=null` (not persisted).
3. **Challenge — Filtered deserialization.** Configure an `ObjectInputFilter` permitting only `com.example.User` before reading `user.ser`. Expected: `allowed User`; a disallowed class throws `InvalidClassException`.
