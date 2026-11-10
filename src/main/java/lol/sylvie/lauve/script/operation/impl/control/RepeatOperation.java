package lol.sylvie.lauve.script.operation.impl.control;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.interpreter.Interpreter;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;

import java.util.Map;

public class RepeatOperation extends Operation {
    public RepeatOperation() {
        super("repeat");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        Node target = substack(context, args, 0);
        for (int i = 0; i < integer(context, args, "i"); i++) {
            Interpreter.walk(context, target);
        }

        return null;
    }
}
