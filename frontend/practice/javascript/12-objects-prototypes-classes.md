# 12 - Objects, Prototypes & Classes — Practice

Source: [12 - Objects, Prototypes & Classes](../../javascript/notes/12-objects-prototypes-classes.md)

## Practice Exercises

1. **Basic — Shared prototype method.** Create a `Point` constructor, add `dist` to `Point.prototype`, and build two points. Expected: correct distances, and both instances reference the same `dist` function.
2. **Intermediate — Class inheritance.** Make `Dog extends Animal`, call `super(name)`, override `speak()`, and add a static `create`. Expected: `"Rex makes a sound — woof"` and `d instanceof Animal === true`.
3. **Challenge — Object.create + mixins.** Build a prototype chain with `Object.create`, mix `canFly` in via `Object.assign`, and inspect ownership. Expected: the inherited `speak()` works, `Object.hasOwn(bird, 'fly')` is `true`, and `Object.hasOwn(dog, 'speak')` is `false`.
