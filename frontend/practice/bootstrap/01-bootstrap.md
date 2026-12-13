# 01 - Bootstrap Framework — Practice

Source: [01 - Bootstrap Framework](../../bootstrap/notes/01-bootstrap.md)

## Practice Exercises

1. **Basic — Build a responsive 3-card row.** Save as `index.html` (with Bootstrap CDN):
   ```html
   <div class="container mt-4">
     <div class="row g-3">
       <div class="col-12 col-md-4"><div class="card p-3">Card 1</div></div>
       <div class="col-12 col-md-4"><div class="card p-3">Card 2</div></div>
       <div class="col-12 col-md-4"><div class="card p-3">Card 3</div></div>
     </div>
   </div>
   ```
   Expected: cards stack vertically on small screens and sit in one 3-column row at `md` and above.

2. **Intermediate — Add a collapsible navbar.** 
   ```html
   <nav class="navbar navbar-expand-lg bg-body-tertiary">
     <div class="container">
       <a class="navbar-brand" href="#">Shop</a>
       <button class="navbar-toggler" data-bs-toggle="collapse" data-bs-target="#nav">
         <span class="navbar-toggler-icon"></span>
       </button>
       <div class="collapse navbar-collapse" id="nav">
         <ul class="navbar-nav ms-auto"><li class="nav-item"><a class="nav-link" href="#">Home</a></li></ul>
       </div>
     </div>
   </nav>
   ```
   Expected: hamburger toggles the menu on small screens; links show inline on `lg+` (requires JS bundle).

3. **Challenge — Build a modal-backed confirm action.** 
   ```html
   <button class="btn btn-danger" data-bs-toggle="modal" data-bs-target="#confirm">Delete</button>
   <div class="modal fade" id="confirm" tabindex="-1"><div class="modal-dialog"><div class="modal-content">
     <div class="modal-header"><h5 class="modal-title">Confirm</h5></div>
     <div class="modal-body">Delete this item?</div>
     <div class="modal-footer"><button class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
     <button class="btn btn-danger">Delete</button></div>
   </div></div></div>
   ```
   Expected: clicking "Delete" opens a centered dialog; "Cancel"/close dismisses it without page reload.
