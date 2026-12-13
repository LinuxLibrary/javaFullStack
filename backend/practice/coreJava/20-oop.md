# ☕ Object-Oriented Programming (OOP) in Java – Complete Notes — Practice

Source: [☕ Object-Oriented Programming (OOP) in Java – Complete Notes](../../coreJava/notes/20-oop.md)

## Practice Exercises

1. **Basic — Class, object, constructor.** Create a `Car` class with fields `brand` and `speed`, a constructor, and a `drive()` method that prints `"<brand> is driving at <speed> km/h"`. Instantiate `new Car("Honda", 80)` and call `drive()`. Expected output: `Honda is driving at 80 km/h`.
2. **Intermediate — Inheritance and overriding.** Define `Employee` with `name` and `salary()` returning `30000`. Subclass `Manager` overrides `salary()` to return `50000` and adds `bonus()` returning `10000`. Store a `Manager` in an `Employee` reference and print `salary()`. Expected: `50000` (runtime polymorphism via overriding).
3. **Challenge — Encapsulation + abstraction.** Create an abstract class `Shape` with abstract `double area()` and concrete `describe()`. Implement `Circle(radius)` and `Rectangle(w,h)`. Put both in a `List<Shape>` and print each `describe()` for radius 2 and rectangle 3x4. Expected: areas `12.566...` and `12.0` (use `Math.PI * r * r`).
