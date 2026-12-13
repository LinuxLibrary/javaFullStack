# 02 - Objects & Arrays (Data Structures)

## Overview
Almost everything in JavaScript is an object. Objects are **key-value maps**
with named properties; arrays are **ordered, indexed** collections. Mastering
their APIs, their reference semantics, and their copy/mutate behavior is the
foundation of all JavaScript programming.

## Why it matters
- API responses, state, config, and DOM data are all object-shaped.
- Most bugs come from accidental **shared references** or wrong array methods.
- `map`/`filter`/`reduce` enable clean, declarative data transformation.

---

## Objects

```js
const employee = {
  name: 'John',
  salary: 30000,
  'designation-title': 'React Developer',  // quote non-identifier keys
};
```

### Access & mutation
```js
employee.name;                    // dot
employee['designation-title'];    // bracket (needed for special chars)
employee.age = 28;                // add
delete employee.age;              // remove
'name' in employee;               // true (own + inherited)
Object.hasOwn(employee, 'name');  // true (own only, modern)
```

### Shorthand & computed keys
```js
const name = 'Ali';
const key = 'role';
const obj = { name, [key]: 'admin', greet() { return 'hi'; } };
```

### Enumerating
```js
Object.keys(obj);    // ['name', ...]
Object.values(obj);
Object.entries(obj); // [['name','Ali'], ...]
for (const [k, v] of Object.entries(obj)) { /* ... */ }
```

### Copying — shallow vs deep
```js
const shallow = { ...obj };                 // shallow clone
const deep = structuredClone(obj);          // deep clone (modern, built-in)
const json  = JSON.parse(JSON.stringify(obj)); // deep (loses functions/Date)
```

```mermaid
flowchart TD
    Orig["user { profile: { city } }"]
    Orig --> Shallow["shallow copy still shares profile"]
    Orig --> Deep["deep clone copies profile too"]
```

> `{...obj}` copies **one level**; nested objects are still shared. Use
> `structuredClone` for genuine deep copies (handles `Map`, `Set`, `Date`).

### Protection
```js
Object.freeze(obj);   // no add/remove/modify (shallow)
Object.seal(obj);     // no add/remove, but modify allowed
Object.isFrozen(obj);
```
All three are **shallow** — nested objects remain mutable.

---

## Arrays
Arrays are objects with numeric indices and a `length` property.

```js
const xs = ['John', 'Jane', 'Doe'];
xs[0];          // 'John'
xs.length;      // 3
xs[99];         // undefined (no error)
```

### Mutating methods (change the original)
```js
xs.push('Zoe');       // add to end -> new length
xs.pop();             // remove from end -> value
xs.unshift('A');      // add to front
xs.shift();           // remove from front
xs.splice(1, 2);      // remove/replace at index
xs.sort((a,b)=>a-b);  // sorts in place
xs.reverse();
xs.fill(0);
```

### Non-mutating methods (return a new array/value)
```js
xs.slice(1, 3);        // copy of a section
xs.concat(more);       // merge
xs.map(fn);            // transform each
xs.filter(fn);         // keep matching
xs.find(fn);           // first match (value)
xs.findIndex(fn);      // first match (index)
xs.some(fn);           // any?
xs.every(fn);          // all?
xs.flat(depth);        // flatten nested
xs.flatMap(fn);        // map + flat
xs.includes(v);        // boolean
xs.indexOf(v);         // index or -1
xs.join(', ');         // to string
xs.at(-1);             // last element (negative index)
```

### `reduce` — the power tool
```js
const total = [1,2,3].reduce((acc, n) => acc + n, 0); // 6

const byId = list.reduce((acc, item) => {
  acc[item.id] = item;
  return acc;
}, {});
```

### Transforming chain
```mermaid
flowchart LR
    Data["[employees]"] --> Filter["filter(active)"] --> Map["map(name)"] --> Sort["sort()"] --> Result["[names]"]
```

```js
const names = employees
  .filter(e => e.active)
  .map(e => e.name)
  .sort();
```

### Iteration protocols
```js
for (const v of xs) {}          // values
xs.forEach((v, i) => {});        // callback; cannot break
for (const [i, v] of xs.entries()) {} // index + value
```

---

## Reference semantics — the critical concept
```js
const a = [1, 2, 3];
const b = a;           // same array
b.push(4);
console.log(a);        // [1,2,3,4]

const c = [...a];      // new array (shallow)
c.push(5);             // a unaffected at top level
```

```mermaid
flowchart TD
    A["a"] --> Arr["[1,2,3]"]
    B["b = a"] --> Arr
    C["c = [...a]"] --> Arr2["[1,2,3] copy"]
```

### Equality
Arrays/objects compare by **reference**, not content:
```js
[1,2,3] === [1,2,3];              // false
JSON.stringify([1,2]) === JSON.stringify([1,2]); // true (hack)
```
Compare element-wise or use a deep-equal utility.

### Sorting pitfalls
`sort()` converts to strings by default:
```js
[10, 9, 1].sort();             // [1, 10, 9]  (lexical!)
[10, 9, 1].sort((a,b)=>a-b);   // [1, 9, 10]
```
Modern engines make `sort` **stable**; still always pass a comparator for
numbers.

---

## Useful patterns
```js
// Deduplicate
const unique = [...new Set(arr)];

// Group by key
const groups = items.reduce((acc, it) => {
  (acc[it.type] ??= []).push(it);
  return acc;
}, {});

// Object <-> Array
Object.fromEntries(entries);
Object.entries(obj);
```

## Common Pitfalls
- Assuming `{...obj}` or `Object.assign` deep-clones (it does not).
- Mutating a function argument, surprising the caller.
- `sort()` lexical ordering for numbers.
- `forEach` cannot `break`; use `for...of` or `some`.
- `const` array/object contents remain mutable.
- `Array(n)` creates **empty slots**, not zeros; use `Array(n).fill(0)`.

## Revision Points
1. Objects are key-value maps; arrays are indexed objects.
2. Objects/arrays are copied by reference; spread is a **shallow** copy.
3. `structuredClone` is the modern deep clone.
4. `map`/`filter`/`reduce` are non-mutating and chainable.
5. `sort` mutates and is lexical by default — pass a comparator.

## Example files
- [code/C02/01object.js](../code/C02/01object.js) (object literal and property access)
- [code/C02/02array.js](../code/C02/02array.js) (array indexing and `.length`)

## Practice Exercises

1. **Basic — Shallow vs deep copy.** Given `const user = { name: "Ava", meta: { city: "Pune" } };`, clone with spread and with `structuredClone`, then change `clone.meta.city = "Delhi"`. Log `user.meta.city` for both cases. Expected output: `"Delhi"` (spread) and `"Pune"` (structuredClone).
2. **Intermediate — Transform employee data.** From `[{name:"Sam",salary:50000,active:true},{name:"Jo",salary:70000,active:false}]`, return active names in uppercase. Expected output: `["SAM"]`.
3. **Challenge — Group and total.** Given orders `[{type:"book",price:200},{type:"pen",price:20},{type:"book",price:300}]`, build an object of totals by `type` using `reduce`. Expected output: `{ book: 500, pen: 20 }`.
