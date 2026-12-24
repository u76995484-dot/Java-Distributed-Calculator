import calculator.common.CalculatorEngine;

/** Lightweight tests; run with the included test.bat script. */
public class CalculatorEngineTest {
    private static int passed = 0;
    private static void check(String name, double actual, double expected) {
        if (Math.abs(actual - expected) > 1.0e-9) throw new AssertionError(name + ": expected " + expected + ", got " + actual);
        passed++;
        System.out.println("PASS: " + name);
    }
    private static void expectError(String name, Runnable action) {
        try { action.run(); throw new AssertionError(name + ": expected an error"); }
        catch (IllegalArgumentException expected) { passed++; System.out.println("PASS: " + name); }
    }
    public static void main(String[] args) {
        check("addition", CalculatorEngine.calculate("ADD", 25, 15), 40);
        check("subtraction", CalculatorEngine.calculate("SUBTRACT", 25, 15), 10);
        check("multiplication", CalculatorEngine.calculate("MULTIPLY", 5, 4), 20);
        check("division", CalculatorEngine.calculate("DIVIDE", 20, 4), 5);
        check("power", CalculatorEngine.calculate("POWER", 2, 5), 32);
        check("square root", CalculatorEngine.calculate("SQRT", 81, 0), 9);
        check("percentage", CalculatorEngine.calculate("PERCENT", 200, 15), 30);
        check("modulo", CalculatorEngine.calculate("MODULO", 17, 5), 2);
        expectError("division by zero", () -> CalculatorEngine.calculate("DIVIDE", 1, 0));
        expectError("negative square root", () -> CalculatorEngine.calculate("SQRT", -1, 0));
        expectError("unknown operation", () -> CalculatorEngine.calculate("UNKNOWN", 1, 2));
        System.out.println("\nAll " + passed + " tests passed.");
    }
}
