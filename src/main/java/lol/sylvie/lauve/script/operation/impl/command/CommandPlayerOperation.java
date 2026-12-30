package lol.sylvie.lauve.script.operation.impl.command;

import com.mojang.brigadier.context.CommandContext;
import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import net.minecraft.commands.CommandSourceStack;

import java.util.Map;

public class CommandPlayerOperation extends Operation {
    public CommandPlayerOperation() {
        super("player");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        CommandContext<CommandSourceStack> ctx = context.getCommandContext();
        if (ctx == null) return null;

        return ctx.getSource().getPlayer();
    }
}
