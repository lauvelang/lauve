package lol.sylvie.lauve.script.operation.impl.command;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.interpreter.Interpreter;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import java.util.Map;
import java.util.Stack;

public class RegisterCommandOperation extends Operation {
    public RegisterCommandOperation() {
        super("register");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        String name = string(context, args, "name");
        Stack<ArgumentBuilder<CommandSourceStack, ?>> stack = context.getWorkingCommand();
        ArgumentBuilder<CommandSourceStack, ?> parent = stack.isEmpty() ? null : stack.peek();

        // Create command
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(name);
        stack.push(root);

        // Adds any extra arguments
        Node setup = substack(context, args, 0);
        Interpreter.walk(context, setup);

        // Command executor
        ArgumentBuilder<CommandSourceStack, ?> last = stack.peek();
        Node executes = substack(context, args, 1);
        last.executes((ctx) -> {
            if (executes == null) return -1;
            context.setCommandContext(ctx);
            Interpreter.walk(context, executes);
            return 0;
        });

        ArgumentBuilder<CommandSourceStack, ?> first = null;
        while (stack.peek() != root) {
            first = stack.pop();
            stack.peek().then(first);
        }
        if (first != null) root.then(first);

        // Add either to outer command or to registry
        if (parent != null) {
            parent.then(root);
            stack.pop();
        } else {
            context.getScript().registerCommand(context.getServer(), root);
            context.getWorkingCommand().clear();
        }

        return null;
    }
}
