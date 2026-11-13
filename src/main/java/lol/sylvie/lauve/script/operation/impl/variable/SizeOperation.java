package lol.sylvie.lauve.script.operation.impl.variable;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import lol.sylvie.lauve.script.types.TypeCoercion;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public class SizeOperation extends Operation {
    public SizeOperation() {
        super("size");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        Object object = object(context, args, "object");

        if ((object instanceof Collection<?> collection)) return collection.size();

        String string = TypeCoercion.toString(object);
        return string.length();
    }
}
