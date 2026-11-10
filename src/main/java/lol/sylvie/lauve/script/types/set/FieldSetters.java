package lol.sylvie.lauve.script.types.set;

import lol.sylvie.lauve.script.types.CoercionRegistry;
import lol.sylvie.lauve.script.types.TypeCoercion;
import net.minecraft.network.chat.PlayerChatMessage;

public class FieldSetters {
    protected static void register(Class<?> handling, CoercionRegistry.FieldSetter handler) {
        CoercionRegistry.register(handling, handler);
    }

    public static void init() {
        // Basic values

        // Int
        CoercionRegistry.FieldSetter intSetter = (object, field, value) -> {
            field.set(object, TypeCoercion.toInt(value));
        };
        CoercionRegistry.register(int.class, intSetter);
        CoercionRegistry.register(Integer.class, intSetter);

        // Let events override the content of player messages
        CoercionRegistry.register(PlayerChatMessage.class, (object, field, value) -> {
            String text = TypeCoercion.toString(value);
            field.set(object, PlayerChatMessage.system(text));
        });
    }
}
