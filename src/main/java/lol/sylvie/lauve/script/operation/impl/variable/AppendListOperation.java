package lol.sylvie.lauve.script.operation.impl.variable;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;

import java.util.List;
import java.util.Map;

public class AppendListOperation extends Operation {
    public AppendListOperation() {
        super("append_list");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        List<Object> list = list(context, args, "list");
        if (list == null) return null;

        Object object = object(context, args, "value");
        try {
            list.add(object);
        } catch (RuntimeException ignored) {}

        return null;
    }
}
