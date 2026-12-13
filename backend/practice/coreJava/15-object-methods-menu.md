# 15 - Object Methods & Menu-driven Programs — Practice

Source: [15 - Object Methods & Menu-driven Programs](../../coreJava/notes/15-object-methods-menu.md)

## Practice Exercises

1. **Basic — Object method call.** Create a `Calculator` class with an instance method `add(int a, int b)` that prints the sum. From `main`, create an object and call `add(10, 25)`. Expected output: `35`.
2. **Intermediate — Menu-driven calculator.** Use a `while` loop to show a menu (`1.Add 2.Subtract 3.Multiply 4.Exit`). Read two numbers and a choice, call instance methods, and exit on `4`. For inputs `1, 8, 2, 4`, expected output: `10` then program exits.
3. **Challenge — Bank menu with object state.** Create an `Account` object with a `balance` field and instance methods `deposit(amount)`, `withdraw(amount)`, `showBalance()`. Drive it with a `while` menu until Exit. For deposit `1000`, withdraw `250`, show balance, exit, expected output: `Deposited: 1000.0`, `Withdrawn: 250.0`, `Balance: 750.0`.
