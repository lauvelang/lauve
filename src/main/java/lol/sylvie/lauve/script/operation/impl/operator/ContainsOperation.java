package lol.sylvie.lauve.script.operation.impl.operator;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import lol.sylvie.lauve.script.types.TypeCoercion;

import java.util.Collection;
import java.util.Map;

public class ContainsOperation extends Operation {
    public ContainsOperation() {
        super("contains");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        Object first = object(context, args, "first");
        Object second = object(context, args, "second");

        if (second instanceof Collection<?> collection)
            return TypeCoercion.coerciveContains(collection, first);

        String firstToString = TypeCoercion.toString(first);
        String secondToString = TypeCoercion.toString(second);
        return secondToString.contains(firstToString);
    }
}
