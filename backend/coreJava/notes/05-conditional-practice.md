# 05 - Conditional Practice (Calculator, Eligibility)

## Overview
This section applies conditional logic to common real-world tasks like implementing a simple calculator and checking eligibility rules.

## Why it matters
Branching logic is central to user-facing applications where decisions depend on input, user selections, and business rules.

## Key Concepts
- Use chained `if` / `else if` / `else` to evaluate multiple cases.
- Check input validity and handle unexpected values gracefully.
- Compare characters (`char`) and strings to drive logic.

## Common Pitfalls
- When comparing characters, use `'+'` not `"+"` (string). Characters are compared using `==`.
- Always include an `else` branch when user input could be invalid.
- For calculators, avoid dividing by zero; validate the divisor.

## How it works
`if`/`else if`/`else` chains are evaluated top-down. The first condition that evaluates to `true` wins and its block executes; the rest of the chain is skipped. This allows you to express mutually exclusive cases cleanly.

## Example snippet (calculator branch)
```java
char op = s.next().charAt(0);
if (op == '+') System.out.println(num1 + num2);
else if (op == '-') System.out.println(num1 - num2);
else System.out.println("Unsupported operation!");
```

## Example files
- [code/C20/SimpleCalculator.java](../code/C20/SimpleCalculator.java) (basic calculator using `if` chains)
- [code/C20/VotingAge.java](../code/C20/VotingAge.java) (check eligibility to vote)
- [code/C20/MarriageAge.java](../code/C20/MarriageAge.java) (check marriage eligibility)

## Practice Exercises

1. **Basic — Voting eligibility check.** Read an age (input: `17`) and print `Eligible to vote` if age >= 18, else `Not eligible to vote`. Expected output: `Not eligible to vote`.
2. **Intermediate — Two-number calculator.** Read `num1=20`, `num2=4`, and operator `op='/'` (char). Use `if / else if` to support `+ - * /` and print the result; if `op` is `/` and `num2` is 0 print `Cannot divide by zero`. Expected output: `5`.
3. **Challenge — Marriage eligibility by gender.** Read gender (`'M'` or `'F'`) and age (`M 20`, `F 19`) and apply rules: male >= 21, female >= 18. Print `Eligible for marriage` or `Not eligible for marriage`; print `Invalid gender` for other inputs. Expected: for `M 20` -> `Not eligible for marriage`, for `F 19` -> `Eligible for marriage`.
