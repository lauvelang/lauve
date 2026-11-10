package lol.sylvie.lauve.script.types.convert;

import lol.sylvie.lauve.script.types.CoercionRegistry;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.world.entity.player.Player;

import java.util.function.Function;

public class StringCoercers {
    protected static void register(Class<?> handles, Function<Object, Object> handler) {
        CoercionRegistry.register(handles, String.class, handler);
    }

    public static void init() {
        register(Player.class, (f) -> ((Player) f).getGameProfile().name());
        register(PlayerChatMessage.class, (f) -> ((PlayerChatMessage) f).signedContent());
    }
}
