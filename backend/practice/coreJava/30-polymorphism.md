# 30 - Polymorphism (Compile-time & Runtime) — Practice

Source: [30 - Polymorphism (Compile-time & Runtime)](../../coreJava/notes/30-polymorphism.md)

## Practice Exercises

1. **Basic — Method overloading.** Create a `Calculator` with `add(int,int)`, `add(double,double)`, and `add(int,int,int)`. Call all three and print results. Expected: `5`, `5.5`, `9` for inputs (2,3), (2.2,3.3), (2,3,4).
2. **Intermediate — Runtime dispatch.** Create `Shape` with `area()` returning `0.0`, and subclasses `Circle(r)` and `Rectangle(w,h)` overriding `area()`. Store them in `List<Shape>` and loop to print areas. Expected: `28.274...` for r=3 and `12.0` for 3x4.
3. **Challenge — Downcast with pattern matching.** Given `List<Animal>` containing a `Dog` and `Cat` (each with `sound()` and `Dog` also has `fetch()`), loop and call `sound()` on all, but call `fetch()` only when `instanceof Dog d` matches. Expected: `Woof`, `Dog fetches!`, `Meow`.
