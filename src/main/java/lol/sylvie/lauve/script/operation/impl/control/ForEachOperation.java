package lol.sylvie.lauve.script.operation.impl.control;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.interpreter.Interpreter;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;

import java.util.Map;

public class ForEachOperation extends Operation {
    public ForEachOperation() {
        super("for_each");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        Node target = substack(context, args, 0);
        String key = string(context, args, "key");
        for (Object object : list(context, args, "collection")) {
            context.setVariable(key, object, false);
            Interpreter.walk(context, target);
        }

        return null;
    }
}
