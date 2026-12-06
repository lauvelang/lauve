package lol.sylvie.lauve.script.operation.impl.command;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import lol.sylvie.lauve.script.types.CommandSimplifier;

import java.util.Map;

public class ArgumentAccessOperation extends Operation {
    public ArgumentAccessOperation() {
        super("accessor");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        String argumentName = string(context, args, "name");
        Object argumentValue = context.getCommandContext().getArgument(argumentName, Object.class);
        return CommandSimplifier.simplify(context.getCommandContext(), argumentValue);
    }
}
