# Java Packages and Modifiers – Complete Notes

## 📦 Packages in Java

### What is a Package?
A package in Java is a namespace that groups related classes and interfaces together. It helps organize code and avoid naming conflicts.

### Types of Packages
1. **Built-in Packages**
   - Provided by Java
   - Example: `java.util`, `java.lang`, `java.io`

2. **User-defined Packages**
   - Created by developers

### Creating a Package
- Use the `package` keyword at the top of a file
- Must be the first statement

### Example Concept
- A package groups similar functionality
- Like folders in a file system

### Benefits of Packages
- Avoids class name conflicts
- Provides access control
- Improves code organization
- Helps reuse code

### Accessing Packages
- Using `import` keyword
- Using fully qualified name

---

## 🔐 Modifiers in Java

Modifiers define access level and behavior of classes, variables, methods, and constructors.

---

## 1. Access Modifiers

### Types of Access Modifiers

| Modifier | Same Class | Same Package | Subclass | Other Package |
|----------|------------|-------------|----------|---------------|
| private  | Yes        | No          | No       | No            |
| default  | Yes        | Yes         | No       | No            |
| protected| Yes        | Yes         | Yes      | No*           |
| public   | Yes        | Yes         | Yes      | Yes           |

\* Protected allows access in other packages only through inheritance.

---

### private
- Accessible only within the same class
- Used for encapsulation

### default (no modifier)
- Accessible within the same package

### protected
- Accessible within package and subclasses

### public
- Accessible everywhere

---

## 2. Non-Access Modifiers

### static
- Belongs to class, not object
- Shared across all instances

### final
- Variable → cannot be changed
- Method → cannot be overridden
- Class → cannot be inherited

### abstract
- Method → no body
- Class → cannot be instantiated

### synchronized
- Used for thread safety

### volatile
- Ensures visibility of changes across threads

### transient
- Skips variable during serialization

### native
- Used to call code written in other languages (like C)

---

## 🧠 Key Concepts

- Packages help organize code logically
- Access modifiers control visibility
- Non-access modifiers control behavior
- Proper use improves maintainability and security

---

## Code Example

```java
package com.school.model;

public class Student {
    private String name;      // only inside Student
    String grade;             // default: same package
    protected int rollNo;     // package + subclasses

    public Student(String name, int rollNo) {
        this.name = name;
        this.rollNo = rollNo;
    }

    public String getName() { return name; }
}

// Usage (same package): Student s = new Student("Asha", 7); s.getName();
```

## 📌 Summary

- Use packages to structure large applications
- Use access modifiers for encapsulation
- Use non-access modifiers for behavior control

These concepts are fundamental for writing clean, maintainable, and scalable Java applications.

## Practice Exercises

1. **Basic — Package and public API.** Create `package demo.util;` class `Greeter` with a `public String hello(String name)` returning `"Hello, <name>"`. From another class in `demo.app`, import and call it with `"Ravi"`. Expected output: `Hello, Ravi`.
2. **Intermediate — Access modifier visibility.** In package `p1`, define `class Base` with `private int a=1; int b=2; protected int c=3; public int d=4;` and print which fields are accessible from (a) another class in `p1` and (b) a subclass in `p2`. Expected: in `p1` see `b,c,d`; in `p2` subclass see `c,d` only.
3. **Challenge — Encapsulation with `final` and `static`.** Build a `com.bank.Account` class with a `private double balance`, a `private static int accountCount`, a `public static final String BANK = "JFS Bank"`, and methods `deposit`/`withdraw` that reject negative amounts. Create two accounts, deposit 500 into one, and print count and bank name. Expected: `Accounts: 2`, `Bank: JFS Bank`, balance becomes `500.0`.
