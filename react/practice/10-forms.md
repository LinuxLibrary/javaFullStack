# 10 - Forms in React — Practice

Source: [10 - Forms in React](../notes/10-forms.md)

## Practice Exercises

1. **Basic — Controlled login form.** Build a login form with controlled `email` and `password` inputs. On submit, prevent default and display the submitted values below the form.
   Expected: Inputs reflect state as the user types; submitting shows the entered values and does not reload the page.

2. **Intermediate — Signup validation.** Add client-side validation: required name, valid email, password min length 8. Show per-field error messages and disable submit when invalid. Use `aria-invalid` and `aria-describedby`.
   Expected: Invalid fields show messages; valid submission clears errors; screen readers can associate errors with inputs.

3. **Challenge — Dynamic order form.** Build a form with a list of line items (product + qty) where users can add/remove rows. Validate that at least one row exists and all quantities are > 0, then submit as JSON.
   Expected: Rows can be added/removed without losing other row values; invalid quantities block submit; payload contains all rows.
