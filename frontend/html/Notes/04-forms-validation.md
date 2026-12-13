# 04 - HTML Forms & Validation

## Overview
Forms are how users send data to a server. HTML provides a rich set of form
controls, native validation, and submission mechanics. A well-built form is
accessible, forgiving, and secure.

## Why it matters
- Login, signup, search, checkout, CRUD screens — all are forms.
- Native validation improves UX and reduces round trips.
- Accessible forms are a legal and ethical requirement in many contexts.
- Forms are the primary attack surface (XSS, CSRF, injection).

## The `<form>` element
```html
<form action="/api/products" method="post" enctype="multipart/form-data">
    <!-- controls -->
    <button type="submit">Save</button>
</form>
```

| Attribute | Purpose |
|-----------|---------|
| `action` | URL that receives the data |
| `method` | `get` or `post` |
| `enctype` | Encoding, esp. for file uploads |
| `novalidate` | Disable native validation |
| `autocomplete` | `on`/`off` hints |
| `target` | Where to open the response |

### GET vs POST
| Aspect | GET | POST |
|--------|-----|------|
| Data location | URL query string | Request body |
| Visibility | Visible in URL/history/logs | Not in URL |
| Length | Limited (~2KB) | Large |
| Idempotent | Yes | No |
| Caching | Yes | No |
| Use | Search/filter | Create/update, sensitive data |

⚠️ **Never use GET for passwords or state-changing operations.**

### `enctype`
| Value | Use |
|-------|-----|
| `application/x-www-form-urlencoded` | Default for text forms |
| `multipart/form-data` | File uploads |
| `text/plain` | Rare; debugging only |

## Form control → name/value pairing
Only controls with a `name` attribute are submitted.
```html
<input type="text" name="productName" value="Pen">
<!-- submits: productName=Pen -->
```
Controls without `name` are ignored. Disabled controls are not submitted.

## `<label>` — accessibility is mandatory
Two ways to associate a label:
```html
<!-- 1. for/id (preferred) -->
<label for="email">Email</label>
<input id="email" name="email" type="email">

<!-- 2. wrapping -->
<label>
    Email
    <input name="email" type="email">
</label>
```
- Clicking the label focuses the field.
- Screen readers announce the label.
- Placeholder is **not** a label — it disappears and has poor contrast.

## `<input>` types
| Type | Purpose | Extra attributes |
|------|---------|------------------|
| `text` | Single-line text | `maxlength`, `pattern` |
| `email` | Email address | `multiple` |
| `password` | Masked input | `minlength` |
| `number` | Numeric | `min`, `max`, `step` |
| `tel` | Phone | `pattern` |
| `url` | URL | — |
| `search` | Search field | — |
| `date` | Date picker | `min`, `max` |
| `time` | Time | `min`, `max` |
| `datetime-local` | Date + time | `min`, `max` |
| `month` / `week` | Month/week | — |
| `range` | Slider | `min`, `max`, `step` |
| `color` | Color picker | — |
| `checkbox` | Multi-select | `checked` |
| `radio` | Single choice | `checked`, shared `name` |
| `file` | File upload | `accept`, `multiple`, `capture` |
| `hidden` | Hidden value | — |
| `submit` / `reset` / `button` | Buttons | `value`, `formaction` |
| `image` | Image button | `src`, `alt` |

### Examples
```html
<label for="name">Name</label>
<input id="name" name="name" type="text"
       placeholder="Arjun" required minlength="2" maxlength="100">

<label for="email">Email</label>
<input id="email" name="email" type="email" required
       autocomplete="email">

<label for="age">Age</label>
<input id="age" name="age" type="number" min="18" max="120" step="1">

<label for="pwd">Password</label>
<input id="pwd" name="password" type="password"
       required minlength="8" autocomplete="new-password">

<label for="phone">Phone</label>
<input id="phone" name="phone" type="tel"
       pattern="[0-9]{10}" title="10 digits">

<label for="range">Volume</label>
<input id="range" name="volume" type="range" min="0" max="100" value="50">
```

### Checkboxes vs radios
```html
<!-- Checkboxes: multiple selections -->
<fieldset>
    <legend>Skills</legend>
    <label><input type="checkbox" name="skills" value="java"> Java</label>
    <label><input type="checkbox" name="skills" value="react"> React</label>
</fieldset>

<!-- Radios: one selection; same name groups them -->
<fieldset>
    <legend>Plan</legend>
    <label><input type="radio" name="plan" value="free" checked> Free</label>
    <label><input type="radio" name="plan" value="pro"> Pro</label>
</fieldset>
```

## `<select>` — dropdown
```html
<label for="category">Category</label>
<select id="category" name="category">
    <option value="">Choose…</option>
    <optgroup label="Stationery">
        <option value="pen">Pen</option>
        <option value="notebook">Notebook</option>
    </optgroup>
    <option value="other">Other</option>
</select>

<!-- multi-select -->
<select name="tags" multiple size="4">
    <option value="new">New</option>
    <option value="sale">Sale</option>
</select>
```

## `<textarea>` — multi-line text
```html
<label for="desc">Description</label>
<textarea id="desc" name="description" rows="4" cols="40"
          maxlength="500" placeholder="Write here…"></textarea>
```
Content goes between tags (not `value`). Use CSS for sizing; `rows`/`cols` are
rough hints.

## `<datalist>` — suggested values
```html
<label for="browser">Browser</label>
<input id="browser" name="browser" list="browsers">
<datalist id="browsers">
    <option value="Chrome">
    <option value="Firefox">
    <option value="Safari">
</datalist>
```
A combobox: users can type a value not in the list.

## `<button>` types
```html
<button type="submit">Submit</button>   <!-- submits the form -->
<button type="reset">Reset</button>     <!-- resets fields -->
<button type="button">Do something</button> <!-- no default action -->
```
⚠️ Inside a form, a `<button>` defaults to `type="submit"`. Always set `type` to
avoid accidental submissions.

## Grouping: `<fieldset>` and `<legend>`
```html
<fieldset>
    <legend>Shipping address</legend>
    <label for="street">Street</label>
    <input id="street" name="street">
    ...
</fieldset>
```
Groups related controls and is announced by screen readers.

## File uploads
```html
<form action="/upload" method="post" enctype="multipart/form-data">
    <label for="file">Profile picture</label>
    <input id="file" name="avatar" type="file"
           accept="image/png, image/jpeg" capture="user">
    <button type="submit">Upload</button>
</form>
```
- `enctype="multipart/form-data"` is **required**.
- `accept` filters the picker; validate on the server.

## Native validation attributes
| Attribute | Meaning |
|-----------|---------|
| `required` | Must be filled |
| `minlength` / `maxlength` | Text length limits |
| `min` / `max` | Numeric/date limits |
| `step` | Increment |
| `pattern` | Regex (whole-value match) |
| `type` | Built-in format checks (email/url/number) |
| `readonly` | Not editable but submitted |
| `disabled` | Not editable and **not submitted** |

### Constraint Validation API
```js
const input = document.querySelector('#email');

if (!input.checkValidity()) {
    input.setCustomValidity('Please enter a valid work email');
    input.reportValidity();
} else {
    input.setCustomValidity('');
}
```
| Method/Property | Purpose |
|-----------------|---------|
| `checkValidity()` | Boolean validity |
| `reportValidity()` | Show native messages |
| `setCustomValidity(msg)` | Custom error (empty clears) |
| `validity` | Detailed `ValidityState` |
| `validationMessage` | Current message |

## Form submission: prevent default for AJAX
```js
document.querySelector('form').addEventListener('submit', async (e) => {
    e.preventDefault();                     // stop full-page navigation
    const data = new FormData(e.target);
    const payload = Object.fromEntries(data.entries());

    const res = await fetch(e.target.action, {
        method: e.target.method,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
    });
    // handle res
});
```

## Accessible form checklist
- Every control has a `<label>` (or `aria-label`).
- Group related controls with `<fieldset>`/`<legend>`.
- Errors are described in text and linked with `aria-describedby`.
- Do not rely on color alone to indicate errors.
- Logical **tab order**; avoid positive `tabindex`.
- Use `autocomplete` for common fields.
- Provide instructions **before** the field, not just as placeholder.
- Ensure adequate touch target sizes.

```html
<label for="email">Email</label>
<input id="email" name="email" type="email" required
       aria-describedby="email-help email-error">
<p id="email-help">We will never share your email.</p>
<p id="email-error" role="alert" hidden>Enter a valid email.</p>
```

## Security considerations
- **Always validate on the server** — client validation is bypassable.
- Escape output to prevent **XSS**.
- Include **CSRF tokens** for state-changing forms on cookie-auth apps.
- Never trust `hidden` inputs for security decisions.
- Rate-limit and CAPTCHA where abuse is possible.

## Common Pitfalls
- Using placeholder as a label.
- Missing `name` attributes (data silently not submitted).
- `<button>` defaulting to submit inside forms.
- Forgetting `enctype` for file uploads.
- Using GET for sensitive data.
- Relying on `disabled` when you need the value submitted (use `readonly`).
- Only client-side validation.
- Poor error messaging (no text, no association).

## Revision Points
1. `action` + `method` + `enctype` define submission.
2. Only named, non-disabled controls are submitted.
3. Label every control (`for`/`id` or wrapping).
4. Use the right `type` for better keyboards and validation.
5. Native validation + Constraint Validation API.
6. `fieldset`/`legend` group controls; `input`/`select`/`textarea` collect data.
7. Always validate server-side; prevent XSS/CSRF.

## Practice Exercises

1. **Basic — Signup form fields.** Build a form with labels and inputs for name (`text`, required), email (`email`), and password (`password`, `minlength="8"`), plus a submit button. Expected: each label focuses its control and native validation blocks empty/invalid submissions.
2. **Intermediate — Choices and grouped controls.** Add a `<fieldset>/<legend>` for "Plan" with two radio buttons (same `name`), a skills checkbox group, and a `<select>` with an `<optgroup>`. Expected: only one plan can be chosen, multiple skills can be checked, and selected values submit as name/value pairs.
3. **Challenge — Validated contact form.** Create a POST contact form with phone (`pattern`), message `<textarea>`, a `datalist`, and helper/error text linked via `aria-describedby`; prevent default in JS and log a `FormData` object. Expected: constraints show helpful errors, and valid submission produces the expected payload without a full page reload.
