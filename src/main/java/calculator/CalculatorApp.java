package calculator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class CalculatorApp {
    private static final String PROMPT = "calc> ";

    private final Calculator calculator;
    private final List<String> history;

    public CalculatorApp() {
        this(new Calculator(), new ArrayList<>());
    }

    CalculatorApp(Calculator calculator, List<String> history) {
        this.calculator = calculator;
        this.history = history;
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        new CalculatorApp().run();
    }

    public void run() {
        System.out.println("Java Calculator");
        System.out.println("Type an expression, 'help', 'history', 'clear', or 'exit'.");

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print(PROMPT);

                if (!scanner.hasNextLine()) {
                    System.out.println();
                    return;
                }

                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    continue;
                }

                String command = input.toLowerCase(Locale.US);
                switch (command) {
                    case "exit":
                    case "quit":
                        System.out.println("Goodbye.");
                        return;
                    case "help":
                        printHelp();
                        continue;
                    case "history":
                        printHistory();
                        continue;
                    case "clear":
                        history.clear();
                        System.out.println("History cleared.");
                        continue;
                    default:
                        evaluateAndPrint(input);
                }
            }
        }
    }

    public static double evaluate(String expression) {
        return new Calculator().evaluate(expression);
    }

    private void evaluateAndPrint(String input) {
        try {
            double result = calculator.evaluate(input);
            String formatted = formatNumber(result);
            history.add(input + " = " + formatted);
            System.out.println(formatted);
        } catch (IllegalArgumentException exception) {
            System.out.println("Error: " + exception.getMessage());
        }
    }

    private void printHelp() {
        System.out.println("Operators: +  -  *  /  %  ^");
        System.out.println("Functions: sqrt(x), abs(x), sin(x), cos(x), tan(x), log(x), ln(x)");
        System.out.println("Constants: pi, e");
        System.out.println("Examples: 2 + 3 * 4, sqrt(81), (5 + 2)^3");
    }

    private void printHistory() {
        if (history.isEmpty()) {
            System.out.println("No calculations yet.");
            return;
        }

        for (int i = 0; i < history.size(); i++) {
            System.out.println((i + 1) + ". " + history.get(i));
        }
    }

    private String formatNumber(double value) {
        if (!Double.isFinite(value)) {
            return Double.toString(value);
        }

        if (value == Math.rint(value)) {
            return String.format(Locale.US, "%.0f", value);
        }

        return String.format(Locale.US, "%.10f", value).replaceFirst("0+$", "").replaceFirst("\\.$", "");
    }
}
