package lol.sylvie.lauve.script.operation.impl.command;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import lol.sylvie.lauve.util.RuntimeCommands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import java.util.Map;
import java.util.Stack;

public class RegisterArgumentOperation extends Operation {
    public RegisterArgumentOperation() {
        super("argument");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        String argumentName = string(context, args, "name");
        ArgumentType<?> argumentType = RuntimeCommands.ARGUMENT_TYPES.getOrDefault(string(context, args, "type"), StringArgumentType::string).get();

        Stack<ArgumentBuilder<CommandSourceStack, ?>> commandStack = context.getWorkingCommand();
        if (commandStack.empty()) return null;

        ArgumentBuilder<CommandSourceStack, ?> arg = Commands.argument(argumentName, argumentType);
        commandStack.push(arg);

        return null;
    }
}
