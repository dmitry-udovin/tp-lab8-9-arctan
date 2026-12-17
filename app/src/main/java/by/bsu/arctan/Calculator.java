package by.bsu.arctan;

import java.util.Locale;
import java.math.BigDecimal;

/** Математика и проверка ввода независимо от Android. */
public final class Calculator {
    private Calculator() { }

    public static double parse(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Введите аргумент x.");
        }
        String normalized = text.trim().replace(',', '.').replace('−', '-');
        if (!normalized.matches("[+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[eE][+-]?[0-9]+)?")) {
            throw new IllegalArgumentException("Введите число, например 1, -0,5 или 1e3.");
        }
        try {
            double value = Double.parseDouble(normalized);
            if ((Double.isNaN(value) || Double.isInfinite(value))) {
                throw new IllegalArgumentException("Число слишком велико для типа double.");
            }
            if (value == 0.0 && new BigDecimal(normalized).signum() != 0) {
                throw new IllegalArgumentException("Число слишком мало для типа double.");
            }
            return value;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Не удалось прочитать число.");
        }
    }

    public static double calculate(double x, boolean degrees) {
        if ((Double.isNaN(x) || Double.isInfinite(x))) throw new IllegalArgumentException("Аргумент должен быть конечным числом.");
        double radians = Math.atan(x);
        return degrees ? Math.toDegrees(radians) : radians;
    }

    public static String format(double value, int precision) {
        if ((Double.isNaN(value) || Double.isInfinite(value))) throw new IllegalArgumentException("Результат должен быть конечным.");
        if (precision != 4 && precision != 6 && precision != 10) {
            throw new IllegalArgumentException("Допустимая точность: 4, 6 или 10 знаков.");
        }
        // Ненулевые очень малые результаты не превращаем в видимый ноль.
        if (value != 0.0 && Math.abs(value) < Math.pow(10, -precision)) {
            return String.format(Locale.US, "%." + precision + "e", value);
        }
        return String.format(Locale.US, "%." + precision + "f", value == 0.0 ? 0.0 : value);
    }
}
