# 02 - Objects & Arrays (Data Structures) — Practice

Source: [02 - Objects & Arrays (Data Structures)](../../javascript/notes/02-javascript-data.md)

## Practice Exercises

1. **Basic — Shallow vs deep copy.** Given `const user = { name: "Ava", meta: { city: "Pune" } };`, clone with spread and with `structuredClone`, then change `clone.meta.city = "Delhi"`. Log `user.meta.city` for both cases. Expected output: `"Delhi"` (spread) and `"Pune"` (structuredClone).
2. **Intermediate — Transform employee data.** From `[{name:"Sam",salary:50000,active:true},{name:"Jo",salary:70000,active:false}]`, return active names in uppercase. Expected output: `["SAM"]`.
3. **Challenge — Group and total.** Given orders `[{type:"book",price:200},{type:"pen",price:20},{type:"book",price:300}]`, build an object of totals by `type` using `reduce`. Expected output: `{ book: 500, pen: 20 }`.
