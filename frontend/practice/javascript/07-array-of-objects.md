# Arrays of Objects (Common Patterns) — Practice

Source: [Arrays of Objects (Common Patterns)](../../javascript/notes/07-array-of-objects.md)

## Practice Exercises

1. **Basic — Find by property.** From `[{name:"A",role:"admin"},{name:"B",role:"user"}]`, use `find` to get the admin object and log its name. Expected output: `A`.
2. **Intermediate — Filter and map.** Given employees `[{name:"Sam",dept:"FE",onsite:true},{name:"Jo",dept:"BE",onsite:true},{name:"Al",dept:"FE",onsite:false}]`, return names of onsite FE employees. Expected output: `["Sam"]`.
3. **Challenge — Reduce to totals.** Given `[{dept:"FE",salary:50},{dept:"BE",salary:40},{dept:"FE",salary:30}]`, compute total salary per dept with `reduce`. Expected output: `{ FE: 80, BE: 40 }`.
