package lol.sylvie.lauve.script.operation.impl.variable;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;

import java.util.Collection;
import java.util.Map;

public class RemoveCollectionOperation extends Operation {
    public RemoveCollectionOperation() {
        super("remove_list");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        Collection<Object> list = collection(context, args, "list");
        if (list == null) return null;

        Object object = object(context, args, "value");
        try {
            list.remove(object);
        } catch (RuntimeException ignored) {}

        return null;
    }
}
