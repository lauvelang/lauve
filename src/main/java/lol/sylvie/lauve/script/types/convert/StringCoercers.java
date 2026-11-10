package lol.sylvie.lauve.script.types.convert;

import lol.sylvie.lauve.script.types.CoercionRegistry;
import net.minecraft.network.chat.PlayerChatMessage;

import java.util.function.Function;

public class StringCoercers {
    protected static void register(Class<?> handles, Function<Object, Object> handler) {
        CoercionRegistry.register(handles, String.class, handler);
    }

    public static void init() {
        register(PlayerChatMessage.class, (f) -> ((PlayerChatMessage) f).signedContent());
    }
}
