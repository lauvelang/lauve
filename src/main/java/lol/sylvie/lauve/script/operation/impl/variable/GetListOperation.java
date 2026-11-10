package lol.sylvie.lauve.script.operation.impl.variable;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;

import java.util.List;
import java.util.Map;

public class GetListOperation extends Operation {
    public GetListOperation() {
        super("get_list");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        List<Object> list = list(context, args, "list");
        if (list == null) return null;

        int index = integer(context, args, "index");
        if (index >= list.size() || index < 0) return null;

        return list.get(index);
    }
}
