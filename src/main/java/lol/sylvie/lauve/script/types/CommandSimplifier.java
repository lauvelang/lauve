package lol.sylvie.lauve.script.types;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;

import java.util.HashMap;
import java.util.List;

public class CommandSimplifier {
    @FunctionalInterface
    interface Converter {
        Object convert(CommandContext<CommandSourceStack> context, Object source);
    }

    private static final HashMap<Class<?>, Converter> SIMPLIFIERS = new HashMap<>();

    public static Object simplify(CommandContext<CommandSourceStack> context, Object source) {
        Converter converter = SIMPLIFIERS.get(source.getClass());
        if (converter == null) return source;
        return converter.convert(context, source);
    }

    private static void register(Class<?> handles, Converter converter) {
        SIMPLIFIERS.put(handles, converter);
    }

    static {
        register(EntitySelector.class, (context, source) -> {
            EntitySelector selector = (EntitySelector) source;
            boolean isSingle = selector.getMaxResults() == 1;
            CommandSourceStack sender = context.getSource();
            try {
                return isSingle ? selector.findSingleEntity(sender) : selector.findEntities(sender);
            } catch (CommandSyntaxException e) {
                return isSingle ? null : List.of();
            }
        });
    }
}
