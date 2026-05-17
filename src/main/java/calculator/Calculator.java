package calculator;

import java.util.Locale;

public final class Calculator {
    public double evaluate(String expression) {
        return new ExpressionParser(expression).parse();
    }

    private static final class ExpressionParser {
        private final String expression;
        private int position;

        private ExpressionParser(String expression) {
            this.expression = expression;
        }

        private double parse() {
            double value = parseExpression();
            skipWhitespace();

            if (!isAtEnd()) {
                throw error("Unexpected character '" + currentChar() + "'");
            }

            return value;
        }

        private double parseExpression() {
            double value = parseTerm();

            while (true) {
                skipWhitespace();

                if (match('+')) {
                    value += parseTerm();
                } else if (match('-')) {
                    value -= parseTerm();
                } else {
                    return value;
                }
            }
        }

        private double parseTerm() {
            double value = parsePower();

            while (true) {
                skipWhitespace();

                if (match('*')) {
                    value *= parsePower();
                } else if (match('/')) {
                    double divisor = parsePower();
                    if (divisor == 0) {
                        throw error("Cannot divide by zero");
                    }
                    value /= divisor;
                } else if (match('%')) {
                    double divisor = parsePower();
                    if (divisor == 0) {
                        throw error("Cannot divide by zero");
                    }
                    value %= divisor;
                } else {
                    return value;
                }
            }
        }

        private double parsePower() {
            double base = parseUnary();
            skipWhitespace();

            if (match('^')) {
                return Math.pow(base, parsePower());
            }

            return base;
        }

        private double parseUnary() {
            skipWhitespace();

            if (match('+')) {
                return parseUnary();
            }

            if (match('-')) {
                return -parseUnary();
            }

            return parsePrimary();
        }

        private double parsePrimary() {
            skipWhitespace();

            if (match('(')) {
                double value = parseExpression();
                skipWhitespace();
                expect(')');
                return value;
            }

            if (isAtEnd()) {
                throw error("Expected a number, constant, function, or '('");
            }

            if (Character.isDigit(currentChar()) || currentChar() == '.') {
                return parseNumber();
            }

            if (Character.isLetter(currentChar())) {
                return parseName();
            }

            throw error("Unexpected character '" + currentChar() + "'");
        }

        private double parseNumber() {
            int start = position;
            boolean hasDigit = false;

            while (!isAtEnd() && Character.isDigit(currentChar())) {
                position++;
                hasDigit = true;
            }

            if (!isAtEnd() && currentChar() == '.') {
                position++;
                while (!isAtEnd() && Character.isDigit(currentChar())) {
                    position++;
                    hasDigit = true;
                }
            }

            if (!hasDigit) {
                throw error("Expected digits around decimal point");
            }

            if (!isAtEnd() && (currentChar() == 'e' || currentChar() == 'E')) {
                position++;
                if (!isAtEnd() && (currentChar() == '+' || currentChar() == '-')) {
                    position++;
                }

                int exponentStart = position;
                while (!isAtEnd() && Character.isDigit(currentChar())) {
                    position++;
                }

                if (position == exponentStart) {
                    throw error("Expected exponent digits");
                }
            }

            String numberText = expression.substring(start, position);
            try {
                return Double.parseDouble(numberText);
            } catch (NumberFormatException exception) {
                throw error("Invalid number '" + numberText + "'");
            }
        }

        private double parseName() {
            int start = position;
            while (!isAtEnd() && Character.isLetter(currentChar())) {
                position++;
            }

            String name = expression.substring(start, position).toLowerCase(Locale.US);
            return switch (name) {
                case "pi" -> Math.PI;
                case "e" -> Math.E;
                case "sqrt", "abs", "sin", "cos", "tan", "log", "ln" -> parseFunction(name);
                default -> throw error("Unknown name '" + name + "'");
            };
        }

        private double parseFunction(String name) {
            skipWhitespace();
            expect('(');
            double argument = parseExpression();
            skipWhitespace();
            expect(')');

            return switch (name) {
                case "sqrt" -> {
                    if (argument < 0) {
                        throw error("sqrt requires a non-negative value");
                    }
                    yield Math.sqrt(argument);
                }
                case "abs" -> Math.abs(argument);
                case "sin" -> Math.sin(argument);
                case "cos" -> Math.cos(argument);
                case "tan" -> Math.tan(argument);
                case "log" -> {
                    if (argument <= 0) {
                        throw error("log requires a positive value");
                    }
                    yield Math.log10(argument);
                }
                case "ln" -> {
                    if (argument <= 0) {
                        throw error("ln requires a positive value");
                    }
                    yield Math.log(argument);
                }
                default -> throw error("Unknown function '" + name + "'");
            };
        }

        private boolean match(char expected) {
            if (!isAtEnd() && currentChar() == expected) {
                position++;
                return true;
            }

            return false;
        }

        private void expect(char expected) {
            if (!match(expected)) {
                throw error("Expected '" + expected + "'");
            }
        }

        private void skipWhitespace() {
            while (!isAtEnd() && Character.isWhitespace(currentChar())) {
                position++;
            }
        }

        private boolean isAtEnd() {
            return position >= expression.length();
        }

        private char currentChar() {
            return expression.charAt(position);
        }

        private IllegalArgumentException error(String message) {
            return new IllegalArgumentException(message + " at position " + (position + 1));
        }
    }
}
