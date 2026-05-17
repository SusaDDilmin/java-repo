# Java Calculator

A small command-line calculator written with only the Java standard library.

## Requirements

- Java JDK 17 or newer

## Compile

```powershell
javac -d out src/main/java/calculator/CalculatorApp.java
```

## Run

```powershell
java -cp out calculator.CalculatorApp
```

## Test

```powershell
javac -d out src/main/java/calculator/CalculatorApp.java src/test/java/calculator/CalculatorSelfTest.java
java -cp out calculator.CalculatorSelfTest
```

## Supported Input

- Basic operators: `+`, `-`, `*`, `/`, `%`
- Powers: `^`
- Parentheses: `(2 + 3) * 4`
- Constants: `pi`, `e`
- Functions: `sqrt`, `abs`, `sin`, `cos`, `tan`, `log`, `ln`

Inside the calculator, type `help` to see commands, or `exit` to quit.

