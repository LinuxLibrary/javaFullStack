# 12 - Objects, Prototypes & Classes

## Overview
JavaScript's object system is **prototype-based**, not classical. Every object
has an internal link (`[[Prototype]]`) to another object, and property lookups
walk that chain. The `class` syntax added in ES2015 is **syntactic sugar** over
this same prototype machinery. Understanding prototypes explains inheritance,
`this`, `new`, and method sharing.

## Why it matters
- It demystifies `class`, `extends`, `super`, and `instanceof`.
- It explains why methods are shared instead of copied per instance.
- Knowing it prevents `this`-binding bugs and prototype-pollution issues.

---

## Object creation patterns

```js
// 1. Object literal
const a = { x: 1 };

// 2. Constructor + new
function Point(x, y) { this.x = x; this.y = y; }
Point.prototype.dist = function () { return Math.hypot(this.x, this.y); };
const p = new Point(3, 4);

// 3. Object.create (explicit prototype)
const base = { greet() { return 'hi'; } };
const child = Object.create(base);

// 4. Class syntax
class Rect { constructor(w) { this.w = w; } area() { return this.w ** 2; } }
```

---

## The prototype chain
```mermaid
flowchart TD
    obj["obj = {x:1}"] --> proto["Object.prototype"]
    proto --> null["null"]
    note1["lookup: own props → prototype → ... → null"]
```

```js
const obj = { x: 1 };
obj.toString;              // found on Object.prototype
Object.getPrototypeOf(obj) === Object.prototype; // true
```

- Property access first checks **own** properties, then the prototype chain.
- The chain ends at `Object.prototype`, whose prototype is `null`.
- `hasOwnProperty` / `Object.hasOwn` only check own properties.

```mermaid
flowchart LR
    Instance["instance.area()"] --> Proto["Class.prototype.area"]
    Proto --> Parent["Parent.prototype"]
    Parent --> ObjProto["Object.prototype"]
    ObjProto --> Null["null → undefined"]
```

---

## `new` — what it actually does
`new Foo(args)`:
1. Creates a new empty object.
2. Sets its `[[Prototype]]` to `Foo.prototype`.
3. Runs `Foo` with `this` = that new object.
4. Returns that object (unless the constructor returns an object explicitly).

```js
function Person(name) { this.name = name; }
Person.prototype.greet = function () { return `Hi, ${this.name}`; };

const bob = new Person('Bob');
bob.greet();                          // "Hi, Bob"
bob instanceof Person;                // true
Object.getPrototypeOf(bob) === Person.prototype; // true
```

> Methods placed on `Person.prototype` are **shared** across all instances,
> saving memory versus defining them inside the constructor.

---

## `class` syntax (ES2015+)
```js
class Animal {
  #secret = 42;                 // private field (true privacy)
  static kingdom = 'Animalia';  // static property

  constructor(name) { this.name = name; }
  speak() { return `${this.name} makes a sound`; }
  get upper() { return this.name.toUpperCase(); }   // getter
  set upper(v) { this.name = v; }                   // setter
  static create(n) { return new Animal(n); }        // static method
}

class Dog extends Animal {
  constructor(name, breed) {
    super(name);                 // must call super before using `this`
    this.breed = breed;
  }
  speak() { return `${super.speak()} — woof`; } // call parent method
}

const d = new Dog('Rex', 'Lab');
d.speak();          // "Rex makes a sound — woof"
d instanceof Animal; // true
```

### Class features table
| Feature | Syntax | Notes |
|---------|--------|-------|
| Constructor | `constructor()` | runs on `new` |
| Instance method | `method() {}` | on prototype (shared) |
| Static method | `static m() {}` | on the class itself |
| Getter/setter | `get x()`/`set x()` | computed access |
| Private field | `#x` | inaccessible outside class |
| Inheritance | `extends` | sets prototype chain |
| Parent call | `super(...)` / `super.m()` | constructor / method |

### Classes are still prototypes
```js
typeof Dog;                    // "function"
Object.getPrototypeOf(Dog.prototype) === Animal.prototype; // true
```
The `class` keyword adds strict mode and non-enumerable methods, but the
underlying model is identical.

```mermaid
classDiagram
    class Animal {
      +name
      +speak()
      +static create()
    }
    class Dog {
      +breed
      +speak()
    }
    Animal <|-- Dog
```

---

## `this` binding rules
`this` depends on **how** a function is called (for normal functions):

| Call form | `this` |
|-----------|--------|
| `obj.method()` | `obj` |
| `fn()` (plain) | `undefined` (strict) / global (sloppy) |
| `new Fn()` | the new instance |
| `fn.call(ctx)` / `fn.apply(ctx)` | `ctx` |
| `fn.bind(ctx)` | permanently `ctx` |
| arrow function | enclosing lexical `this` |
| DOM handler `el.onclick` | the element |

```js
const obj = {
  name: 'A',
  regular() { return this.name; },
  arrow: () => this.name,   // lexical `this` — NOT obj
};
obj.regular(); // "A"
obj.arrow();   // undefined (or outer this.name)
```

### Losing `this`
```js
const fn = obj.regular;
fn(); // this is not obj → undefined
const bound = obj.regular.bind(obj);
bound(); // "A"
```

---

## Prototypal inheritance without classes
```js
const animal = { speak() { return 'sound'; } };
const dog = Object.create(animal);
dog.speak();                 // inherited "sound"
Object.hasOwn(dog, 'speak'); // false — it's on the prototype
```

Object composition (mixins) is often preferred over deep inheritance:
```js
const canFly = { fly() { return 'flying'; } };
const bird = Object.assign({}, canFly, { name: 'Tweety' });
bird.fly();
```

---

## Prototype pollution (security)
Adding to `Object.prototype` affects **all** objects:
```js
// NEVER do this:
Object.prototype.polluted = true;
// every object now "has" .polluted — can break apps & enable exploits
```
When merging untrusted JSON, guard against `__proto__`, `constructor`, and
`prototype` keys.

## Common Pitfalls
- Relying on `this` in a detached method (use `.bind` or arrows carefully).
- Adding methods inside constructors (recreates them per instance).
- Extending `Object.prototype` (global pollution).
- Forgetting `super()` before `this` in derived constructors.
- Assuming arrow functions have their own `this`.
- Using `instanceof` across realms/iframes (prototypes differ).

## Revision Points
1. Objects inherit through the `[[Prototype]]` chain ending at `null`.
2. `class` is sugar over prototypes; methods live on the prototype.
3. `new` creates an object, links the prototype, runs the constructor.
4. `this` is determined by the call site (except arrows: lexical).
5. Prefer composition; never pollute `Object.prototype`.

## Practice Exercises

1. **Basic — Shared prototype method.** Create a `Point` constructor, add `dist` to `Point.prototype`, and build two points. Expected: correct distances, and both instances reference the same `dist` function.
2. **Intermediate — Class inheritance.** Make `Dog extends Animal`, call `super(name)`, override `speak()`, and add a static `create`. Expected: `"Rex makes a sound — woof"` and `d instanceof Animal === true`.
3. **Challenge — Object.create + mixins.** Build a prototype chain with `Object.create`, mix `canFly` in via `Object.assign`, and inspect ownership. Expected: the inherited `speak()` works, `Object.hasOwn(bird, 'fly')` is `true`, and `Object.hasOwn(dog, 'speak')` is `false`.
