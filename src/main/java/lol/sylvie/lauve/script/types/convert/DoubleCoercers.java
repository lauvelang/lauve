package lol.sylvie.lauve.script.types.convert;

import lol.sylvie.lauve.script.types.CoercionRegistry;

import java.util.function.Function;

public class DoubleCoercers {
    protected static void register(Class<?> handles, Function<Object, Object> handler) {
        CoercionRegistry.register(handles, Double.class, handler);
    }

    public static void init() {

    }
}
