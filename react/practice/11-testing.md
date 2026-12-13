# 11 - Testing React Applications — Practice

Source: [11 - Testing React Applications](../notes/11-testing.md)

## Practice Exercises

1. **Basic — Counter test.** Write a React Testing Library test for a `Counter` component that asserts initial "Count: 0" and clicks the Increment button using `user-event`.
   Expected: The test passes and verifies "Count: 1" appears after click; queries use `getByRole`/`getByText`.

2. **Intermediate — Async fetch test.** Test a `UserProfile` component that loads a user on mount. Use `findByText` to await the rendered name and `queryByText` to assert the loading state disappears.
   Expected: Test waits for async render without manual timers; loading and loaded states are both asserted.

3. **Challenge — Form submission with MSW.** Test a signup form: type invalid input and assert validation errors, then type valid input, submit, and assert the success message. Mock the POST endpoint with MSW.
   Expected: Validation errors appear for bad input; a valid submit triggers the mocked request and renders the success UI; no real network call is made.
