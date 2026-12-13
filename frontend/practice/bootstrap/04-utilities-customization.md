# 04 - Bootstrap Utilities & Customization — Practice

Source: [04 - Bootstrap Utilities & Customization](../../bootstrap/notes/04-utilities-customization.md)

## Practice Exercises

1. **Basic — Spacing and flex utilities.** 
   ```html
   <div class="d-flex justify-content-between align-items-center p-3 mt-4 border">
     <span class="fw-bold">Total</span>
     <span class="text-bg-primary px-2 rounded">$42</span>
   </div>
   ```
   Expected: a padded, bordered row with label left and a blue price pill right, vertically centered.

2. **Intermediate — Responsive show/hide.** 
   ```html
   <div class="d-none d-md-block alert alert-info">Desktop-only notice</div>
   <div class="d-block d-md-none alert alert-warning">Mobile-only notice</div>
   ```
   Expected: only the info alert shows at `md+`; only the warning alert shows below `md` (no overlap).

3. **Challenge — Theme customization with CSS variables.** 
   ```html
   <style>
     :root { --bs-primary: #6d28d9; --bs-primary-rgb: 109,40,217; --bs-border-radius: 0.75rem; }
   </style>
   <button class="btn btn-primary">Brand</button>
   <div class="bg-primary-subtle text-primary-emphasis p-3 rounded">Themed box</div>
   ```
   Expected: button and subtle box render in purple (not default blue) with rounded corners; no SCSS build required.
