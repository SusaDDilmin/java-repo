package calculator;

public class CalculatorSelfTest {
    private static final double EPSILON = 0.000000001;

    public static void main(String[] args) {
        assertExpression("2 + 3", 5);
        assertExpression("2 + 3 * 4", 14);
        assertExpression("(2 + 3) * 4", 20);
        assertExpression("2^3^2", 512);
        assertExpression("sqrt(81)", 9);
        assertExpression("abs(-7)", 7);
        assertExpression("log(1000)", 3);
        assertExpression("ln(e)", 1);
        assertFails("10 / 0");
        assertFails("sqrt(-1)");

        System.out.println("All calculator self-tests passed.");
    }

    private static void assertExpression(String expression, double expected) {
        double actual = CalculatorApp.evaluate(expression);
        if (Math.abs(actual - expected) > EPSILON) {
            throw new AssertionError(expression + " expected " + expected + " but got " + actual);
        }
    }

    private static void assertFails(String expression) {
        try {
            CalculatorApp.evaluate(expression);
            throw new AssertionError(expression + " should have failed");
        } catch (IllegalArgumentException expected) {
            // Expected path.
        }
    }
}

