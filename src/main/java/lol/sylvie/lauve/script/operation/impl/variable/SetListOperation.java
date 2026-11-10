package lol.sylvie.lauve.script.operation.impl.variable;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;

import java.util.List;
import java.util.Map;

public class SetListOperation extends Operation {
    public SetListOperation() {
        super("set_list");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        List<Object> list = list(context, args, "list");
        if (list == null) return null;

        int index = integer(context, args, "index");
        Object object = object(context, args, "value");
        try {
            list.set(index, object);
        } catch (RuntimeException ignored) {}

        return null;
    }
}
