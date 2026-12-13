# 03 - Bootstrap Components — Practice

Source: [03 - Bootstrap Components](../../bootstrap/notes/03-components.md)

## Practice Exercises

1. **Basic — Dismissible alert and badge.** 
   ```html
   <div class="alert alert-success alert-dismissible fade show" role="alert">
     Saved <span class="badge text-bg-success ms-2">OK</span>
     <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
   </div>
   ```
   Expected: alert renders green with a badge; clicking the close button removes it (JS bundle required).

2. **Intermediate — Accordion FAQ.** 
   ```html
   <div class="accordion" id="faq">
     <div class="accordion-item">
       <h2 class="accordion-header"><button class="accordion-button" data-bs-toggle="collapse" data-bs-target="#q1">What is Bootstrap?</button></h2>
       <div id="q1" class="accordion-collapse collapse show" data-bs-parent="#faq"><div class="accordion-body">A CSS framework.</div></div>
     </div>
   </div>
   ```
   Expected: clicking the header toggles the panel; with multiple items sharing `data-bs-parent`, only one stays open.

3. **Challenge — Modal with JS event hook.** 
   ```html
   <button class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#m">Open</button>
   <div class="modal fade" id="m" tabindex="-1"><div class="modal-dialog"><div class="modal-content">
     <div class="modal-body">Hello</div></div></div></div>
   <script>
     document.getElementById('m').addEventListener('hidden.bs.modal', () => console.log('closed'));
   </script>
   ```
   Expected: modal opens/closes normally and the console prints `closed` each time it is dismissed.
