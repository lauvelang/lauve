package lol.sylvie.lauve.script.types;

import lol.sylvie.lauve.Lauve;
import lol.sylvie.lauve.script.types.convert.BooleanCoercers;
import lol.sylvie.lauve.script.types.convert.DoubleCoercers;
import lol.sylvie.lauve.script.types.convert.StringCoercers;
import lol.sylvie.lauve.script.types.set.FieldSetters;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.function.Function;

public class CoercionRegistry {
    // Map<Source Class, Map<Target Class, FunctionThatConverts>>
    private static final HashMap<Class<?>, HashMap<Class<?>, Function<Object, Object>>> converters = new HashMap<>();
    private static final HashMap<Class<?>, FieldSetter> setters = new HashMap<>();

    @FunctionalInterface
    public interface FieldSetter {
        void set(Object object, Field field, Object value) throws IllegalAccessException;
    }

    public static void register(Class<?> from, Class<?> to, Function<Object, Object> function) {
        HashMap<Class<?>, Function<Object, Object>> converterMap = converters.computeIfAbsent(from, (_) -> new HashMap<>());
        converterMap.put(to, function);
    }

    public static void register(Class<?> handling, FieldSetter handler) {
        setters.put(handling, handler);
    }

    static {
        DoubleCoercers.init();
        StringCoercers.init();
        BooleanCoercers.init();

        FieldSetters.init();
    }

    @SuppressWarnings("unchecked")
    public static @Nullable <T> T convert(Object source, Class<T> destination) {
        if (source == null) return null;

        Function<Object, Object> converter = null;
        Class<?> sourceClass = source.getClass();
        HashSet<Class<?>> childClasses = new HashSet<>();

        while (converter == null && sourceClass != Object.class) {
            HashMap<Class<?>, Function<Object, Object>> converterMap = converters.get(sourceClass);
            if (converterMap != null) {
                converter = converterMap.get(destination);
            }

            childClasses.add(sourceClass);
            sourceClass = sourceClass.getSuperclass();
        }

        if (childClasses.size() > 1) { // Cache the whole superclass traversal
            for (Class<?> child : childClasses) {
                register(child, destination, converter);
            }
        };

        return converter != null ? (T) converter.apply(source) : null;
    }

    public static boolean set(Object object, Field field, Object value) throws IllegalAccessException {
        Class<?> fieldClass = field.getType();
        FieldSetter setter = setters.get(fieldClass);

        while (setter == null && fieldClass != null && fieldClass != Object.class) {
            fieldClass = fieldClass.getSuperclass();
            setter = setters.get(fieldClass);
        }

        if (setter != null) {
            field.setAccessible(true);
            setter.set(object, field, value);
            return true;
        }

        return false;
    }
}
