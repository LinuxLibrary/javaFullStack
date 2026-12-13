# 15 - Object Methods & Menu-driven Programs

## Overview
This section demonstrates using object-oriented structure (classes and methods) and building menu-driven console applications where the user selects options repeatedly.

## Why it matters
Menu-driven programs are a simple way to build interactive tools. Organizing behavior into methods and objects improves readability and reusability.

## Key Concepts
- Create a class with instance methods to encapsulate behavior.
- Instantiate objects and call methods to perform operations.
- Use a loop (e.g., `while`) to keep presenting the menu until the user opts to exit.

## Common Pitfalls
- Not validating user input can lead to exceptions (e.g., entering text where numbers are expected).
- Forgetting to close the `Scanner` at the end of the program.

## How it works
Menu-driven programs typically loop until an exit option is selected. Each menu choice maps to a method call or a block of logic; structuring code into methods keeps the menu loop concise and easier to maintain.

## Example snippet (menu loop)
```java
while (true) {
    System.out.println("1. Addition\n2. Exit");
    int choice = scanner.nextInt();
    if (choice == 5) break;
    // ... handle options ...
}
```

## Example files
- [code/C34/ParamsCalculator.java](../code/C34/ParamsCalculator.java) (calculator using instance methods)
- [code/C34/Game.java](../code/C34/Game.java) (skeleton of a game using methods and loops)

## Practice Exercises

1. **Basic — Object method call.** Create a `Calculator` class with an instance method `add(int a, int b)` that prints the sum. From `main`, create an object and call `add(10, 25)`. Expected output: `35`.
2. **Intermediate — Menu-driven calculator.** Use a `while` loop to show a menu (`1.Add 2.Subtract 3.Multiply 4.Exit`). Read two numbers and a choice, call instance methods, and exit on `4`. For inputs `1, 8, 2, 4`, expected output: `10` then program exits.
3. **Challenge — Bank menu with object state.** Create an `Account` object with a `balance` field and instance methods `deposit(amount)`, `withdraw(amount)`, `showBalance()`. Drive it with a `while` menu until Exit. For deposit `1000`, withdraw `250`, show balance, exit, expected output: `Deposited: 1000.0`, `Withdrawn: 250.0`, `Balance: 750.0`.
