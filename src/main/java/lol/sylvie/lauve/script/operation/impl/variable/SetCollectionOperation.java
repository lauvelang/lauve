package lol.sylvie.lauve.script.operation.impl.variable;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;

import java.util.List;
import java.util.Map;

public class SetCollectionOperation extends Operation {
    public SetCollectionOperation() {
        super("set_list");
    }

    @SuppressWarnings("unchecked")
    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        Object data = object(context, args, "data");
        if (data == null) return null;

        Object object = object(context, args, "value");
        try {
            if (data instanceof Map map) {
                String key = string(context, args, "index");
                map.put(key, object);
            } else if (data instanceof List list) {
                int index = integer(context, args, "index");
                list.set(index, object);
            }
        } catch (RuntimeException ignored) {}

        return null;
    }
}
