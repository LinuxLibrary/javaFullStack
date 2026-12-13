# 04 - HTML Forms & Validation — Practice

Source: [04 - HTML Forms & Validation](../../html/Notes/04-forms-validation.md)

## Practice Exercises

1. **Basic — Signup form fields.** Build a form with labels and inputs for name (`text`, required), email (`email`), and password (`password`, `minlength="8"`), plus a submit button. Expected: each label focuses its control and native validation blocks empty/invalid submissions.
2. **Intermediate — Choices and grouped controls.** Add a `<fieldset>/<legend>` for "Plan" with two radio buttons (same `name`), a skills checkbox group, and a `<select>` with an `<optgroup>`. Expected: only one plan can be chosen, multiple skills can be checked, and selected values submit as name/value pairs.
3. **Challenge — Validated contact form.** Create a POST contact form with phone (`pattern`), message `<textarea>`, a `datalist`, and helper/error text linked via `aria-describedby`; prevent default in JS and log a `FormData` object. Expected: constraints show helpful errors, and valid submission produces the expected payload without a full page reload.
