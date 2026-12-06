package lol.sylvie.lauve.util;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.RootCommandNode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.MinecraftServer;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;

public class RuntimeCommands {
    private static void resendCommands(MinecraftServer server, Commands commands) {
        server.getPlayerList().getPlayers().forEach(commands::sendCommands);
    }

    public static void register(MinecraftServer server, LiteralArgumentBuilder<CommandSourceStack> root) {
        Commands commands = server.getCommands();
        commands.getDispatcher().register(root);
        resendCommands(server, commands);
    }

    // classtweaker doesn't work on brigadier for some reason
    public static void removeFromMap(Object object, String fieldName, String keyName) {
        try {
            Field field = object.getClass()
                    .getSuperclass()
                    .getDeclaredField(fieldName);
            field.setAccessible(true);

            Object map = field.get(object);
            ((Map<?, ?>) map).remove(keyName);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    public static void unregister(MinecraftServer server, LiteralArgumentBuilder<CommandSourceStack> command) {
        Commands commands = server.getCommands();
        RootCommandNode<CommandSourceStack> root = commands.getDispatcher().getRoot();
        String name = command.getLiteral();
        removeFromMap(root, "children", name);
        removeFromMap(root, "literals", name);
        resendCommands(server, commands);
    }

    public static final Map<String, Supplier<ArgumentType<?>>> ARGUMENT_TYPES = Map.of(
            "string", StringArgumentType::string,
            "integer", IntegerArgumentType::integer,
            "decimal", DoubleArgumentType::doubleArg,
            "entity", EntityArgument::entity,
            "player", EntityArgument::player,
            "entities", EntityArgument::entities,
            "players", EntityArgument::players
    );
}
