package lol.sylvie.lauve.script.operation.impl.variable;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;

import java.util.List;
import java.util.Map;

public class GetCollectionOperation extends Operation {
    public GetCollectionOperation() {
        super("get_list");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        Object data = object(context, args, "data");
        if (data == null) return null;

        try {
            if (data instanceof Map map) {
                String key = string(context, args, "index");
                return map.get(key);
            } else if (data instanceof List list) {
                int index = integer(context, args, "index");
                if (index >= list.size() || index < 0) return null;
                return list.get(index);
            }
        } catch (RuntimeException ignored) {}

        return null;
    }
}
