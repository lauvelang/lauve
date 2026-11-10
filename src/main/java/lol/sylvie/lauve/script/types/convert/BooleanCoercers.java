package lol.sylvie.lauve.script.types.convert;

import lol.sylvie.lauve.script.types.CoercionRegistry;

import java.util.function.Function;

public class BooleanCoercers {
    protected static void register(Class<?> handles, Function<Object, Object> handler) {
        CoercionRegistry.register(handles, Boolean.class, handler);
    }

    public static void init() {

    }
}
