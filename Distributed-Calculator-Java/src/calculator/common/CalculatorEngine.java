package calculator.common;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Performs the arithmetic operations requested by remote clients. */
public final class CalculatorEngine {
    private CalculatorEngine() { }

    public static double calculate(String operation, double a, double b) {
        double result;
        switch (operation) {
            case "ADD": result = a + b; break;
            case "SUBTRACT": result = a - b; break;
            case "MULTIPLY": result = a * b; break;
            case "DIVIDE":
                if (b == 0.0d) throw new IllegalArgumentException("Cannot divide by zero.");
                result = a / b; break;
            case "POWER": result = Math.pow(a, b); break;
            case "SQRT":
                if (a < 0.0d) throw new IllegalArgumentException("Square root of a negative number is not supported.");
                result = Math.sqrt(a); break;
            case "PERCENT": result = (a * b) / 100.0d; break;
            case "MODULO":
                if (b == 0.0d) throw new IllegalArgumentException("Cannot calculate modulo by zero.");
                result = a % b; break;
            default: throw new IllegalArgumentException("Unsupported operation: " + operation);
        }
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            throw new IllegalArgumentException("The operation produced a value outside the supported numeric range.");
        }
        return result;
    }

    public static String format(double value) {
        if (value == Math.rint(value) && Math.abs(value) < 1.0e15) {
            return String.format(Locale.US, "%.0f", value);
        }
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
        DecimalFormat format = new DecimalFormat("0.###############", symbols);
        format.setGroupingUsed(false);
        return format.format(value);
    }
}
