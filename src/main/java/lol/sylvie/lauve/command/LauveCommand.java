package lol.sylvie.lauve.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import lol.sylvie.lauve.Lauve;
import lol.sylvie.lauve.script.runtime.Runtime;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.ReloadCommand;

import java.text.DecimalFormat;

public class LauveCommand {
    private static final DecimalFormat TIME_FORMAT = new DecimalFormat("0.00");
    public static LiteralArgumentBuilder<CommandSourceStack> reloadCommand() {
        return Commands.literal("reload").executes(context -> {
            long start = System.nanoTime();
            Runtime.reloadAll();
            long diff = System.nanoTime() - start;

            float diffMs = (float) diff / 1_000_000;
            context.getSource().sendSuccess(() -> Component.literal("Reloaded scripts in " + TIME_FORMAT.format(diffMs) + "ms!"), true);

            return 0;
        });
    }

    public static LiteralArgumentBuilder<CommandSourceStack> listCommand() {
        return Commands.literal("list").executes(context -> {
            context.getSource().sendSuccess(() -> Component.literal("Lauve Scripts:"), false);
            Runtime.getScripts().forEach(script -> {
                context.getSource().sendSuccess(() -> Component.literal("- " + script.getFile().getName()), false);
            });

            return 0;
        });
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext ctx, Commands.CommandSelection environment) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(Lauve.MOD_ID)
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));

        root.then(reloadCommand());
        root.then(listCommand());

        dispatcher.register(root);
    }

    public static void init() {
        CommandRegistrationCallback.EVENT.register(LauveCommand::register);
    }
}
