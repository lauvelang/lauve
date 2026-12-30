package lol.sylvie.lauve.script.operation.impl.operator;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;

import java.util.Map;

public class NewVec3Operation extends Operation {
    public NewVec3Operation() {
        super("new_vec3");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        return xyz(context, args);
    }
}
