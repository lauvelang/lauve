package lol.sylvie.lauve.script.operation.impl.operator;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.function.Function;

public class FieldVec3Operation extends Operation {
    private final Function<Vec3, Double> getter;
    public FieldVec3Operation(String name, Function<Vec3, Double> getter) {
        super(name);
        this.getter = getter;
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        Vec3 vec = vec3(context, args, "vector");
        return getter.apply(vec);
    }
}
