# 02 - Bootstrap Grid & Layout — Practice

Source: [02 - Bootstrap Grid & Layout](../../bootstrap/notes/02-grid-layout.md)

## Practice Exercises

1. **Basic — Two-column responsive layout.** 
   ```html
   <div class="container">
     <div class="row">
       <div class="col-12 col-md-8 bg-light p-3">Main</div>
       <div class="col-12 col-md-4 bg-secondary text-white p-3">Sidebar</div>
     </div>
   </div>
   ```
   Expected: sidebar stacks under main on mobile, sits as a 4/12 right column from `md` upward.

2. **Intermediate — Centered block with offsets/gutters.** 
   ```html
   <div class="container">
     <div class="row g-4 justify-content-center">
       <div class="col-md-4 offset-md-0">A</div>
       <div class="col-md-4">B</div>
     </div>
   </div>
   ```
   Expected: two 4-column blocks centered with a visible gutter; on mobile they stack full-width.

3. **Challenge — Nested grid for a dashboard.** 
   ```html
   <div class="row">
     <div class="col-lg-8">
       <div class="row row-cols-1 row-cols-sm-2 g-3">
         <div class="col"><div class="card p-3">Metric 1</div></div>
         <div class="col"><div class="card p-3">Metric 2</div></div>
       </div>
     </div>
     <aside class="col-lg-4"><div class="card p-3 h-100">Activity</div></aside>
   </div>
   ```
   Expected: metric cards form a 2-up grid inside the main 8/12 area; the activity panel fills the 4/12 aside at `lg+` and stacks below on small screens.
