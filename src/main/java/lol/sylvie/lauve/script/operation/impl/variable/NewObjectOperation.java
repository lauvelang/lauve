package lol.sylvie.lauve.script.operation.impl.variable;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.function.Supplier;

public class NewObjectOperation extends Operation {
    public static Map<String, Supplier<Object>> HANDLERS = Map.of(
            "list", ArrayList::new,
            "map", HashMap::new,
            "set", HashSet::new
    );

    public NewObjectOperation() {
        super("new_object");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        String type = string(context, args, "type");
        return HANDLERS.getOrDefault(type, HANDLERS.get("list")).get();
    }
}
