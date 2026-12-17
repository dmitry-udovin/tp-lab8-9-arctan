import by.bsu.arctan.Calculator;

public final class CalculatorTest {
    private static int assertions;
    private static void equal(double expected, double actual, double tolerance) {
        assertions++;
        if (Math.abs(expected - actual) > tolerance) throw new AssertionError(expected + " != " + actual);
    }
    private static void invalid(String input) {
        assertions++;
        try {Calculator.parse(input); throw new AssertionError("Accepted: " + input);}
        catch (IllegalArgumentException expected) { }
    }
    public static void main(String[] args) {
        equal(0, Calculator.calculate(0, false), 0);
        equal(Math.PI / 4, Calculator.calculate(1, false), 1e-15);
        equal(45, Calculator.calculate(1, true), 1e-12);
        equal(-45, Calculator.calculate(-1, true), 1e-12);
        equal(Math.PI / 3, Calculator.calculate(Math.sqrt(3), false), 1e-15);
        equal(-0.5, Calculator.parse(" −0,5 "), 0);
        equal(1000, Calculator.parse("1e3"), 0);
        equal(0.5, Calculator.parse(".5"), 0);
        equal(1, Calculator.parse("1."), 0);
        for (String text : new String[]{null,""," ","abc","NaN","Infinity","1e309","1e-9999","1,2.3","1/0","0x1.0p1"}) invalid(text);
        double previous = -2;
        for (int i = -100; i <= 100; i++) {
            double x = i / 10.0, y = Calculator.calculate(x, false);
            assertions++;
            if (y < previous || y <= -Math.PI/2 || y >= Math.PI/2) throw new AssertionError("Range or monotonicity");
            previous = y;
            equal(-y, Calculator.calculate(-x, false), 1e-15);
        }
        assertions++; if (!Calculator.format(45,4).equals("45.0000")) throw new AssertionError("Formatting");
        assertions++; if (!Calculator.format(1e-20,6).contains("e")) throw new AssertionError("Tiny formatting");
        assertions++; if (Calculator.format(-0.0,4).startsWith("-")) throw new AssertionError("Negative zero");
        System.out.println("Calculator: " + assertions + " assertions passed");
    }
}
