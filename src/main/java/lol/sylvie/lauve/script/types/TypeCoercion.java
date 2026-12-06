package lol.sylvie.lauve.script.types;

import lol.sylvie.lauve.Lauve;

import java.lang.reflect.Field;
import java.util.Collection;

public class TypeCoercion {
    // Getters
    public static boolean canBeNumber(Object value) {
        if (value instanceof Number) return true;

        if (value instanceof String str) {
            try {
                Double.parseDouble(str);
                return true;
            } catch (NumberFormatException ignored) {
                return false;
            }
        }

        return value instanceof Boolean;
    }

    public static double toNumber(Object value) {
        if (value instanceof Number number) return number.doubleValue();
        if (value instanceof String string) return Double.parseDouble(string);
        if (value instanceof Boolean bool) return bool ? 1 : 0;

        Double registered = CoercionRegistry.convert(value, Double.class);
        if (registered != null) return registered;

        return 0d;
    }

    // FIXME: imprecise double -> integer conversion
    public static int toInt(Object object) {
        return (int) toNumber(object);
    }

    public static String toString(Object value) {
        if (value instanceof String string) return string;
        if (value instanceof Number number) return String.valueOf(number);
        if (value instanceof Boolean bool) return String.valueOf(bool);

        String registered = CoercionRegistry.convert(value, String.class);
        if (registered != null) return registered;

        return value == null ? "" : value.toString();
    }

    public static boolean toBool(Object value) {
        if (value instanceof Boolean bool) return bool;
        if (TypeCoercion.canBeNumber(value)) return TypeCoercion.toNumber(value) != 0;
        if (value instanceof String string) return Boolean.parseBoolean(string);

        Boolean registered = CoercionRegistry.convert(value, Boolean.class);
        if (registered != null) return registered;

        return value != null;
    }

    public static boolean fuzzyEquals(double x, double y) {
        return Math.abs(x - y) < 1E-6;
    }

    public static boolean coerciveEquals(Object first, Object second) {
        // If either are null, they can only be equal if both are null
        if (first == null || second == null) {
            return (first == null && second == null);
        }

        // Fuzzy number equality
        if (TypeCoercion.canBeNumber(first) && TypeCoercion.canBeNumber(second)) {
            double firstD = TypeCoercion.toNumber(first);
            double secondD = TypeCoercion.toNumber(second);
            return TypeCoercion.fuzzyEquals(firstD, secondD);
        }

        // Equate string values otherwise
        // TODO: Check if this catches all cases
        String firstValue = TypeCoercion.toString(first);
        String secondValue = TypeCoercion.toString(second);
        return firstValue.equals(secondValue);
    }

    public static boolean coerciveContains(Collection<?> collection, Object value) {
        return collection.stream().anyMatch(obj -> coerciveEquals(obj, value));
    }

    // Setters
    public static void setField(Object object, Field field, Object value) throws IllegalAccessException {
        try {
            if (!CoercionRegistry.set(object, field, value))
                field.set(object, value);
        } catch (RuntimeException e) {
            Lauve.LOGGER.error("Couldn't set field", e);
        }

    }
}
