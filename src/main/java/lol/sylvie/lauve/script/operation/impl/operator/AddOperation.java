package lol.sylvie.lauve.script.operation.impl.operator;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import lol.sylvie.lauve.script.types.TypeCoercion;
import net.minecraft.world.phys.Vec3;

import java.util.Map;

public class AddOperation extends Operation {
    private boolean subtract;

    public AddOperation(String name, boolean subtract) {
        super(name);
        this.subtract = subtract;
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        Object first = object(context, args, "first");
        Object second = object(context, args, "second");

        boolean isFirstNumber = TypeCoercion.canBeNumber(first);
        boolean isSecondNumber = TypeCoercion.canBeNumber(second);
        int inverter = (subtract ? -1 : 1);

        if (isFirstNumber && isSecondNumber) {
            return TypeCoercion.toNumber(first) + (TypeCoercion.toNumber(second) * inverter);
        }

        if (first instanceof Vec3 firstVec) {
            if (second instanceof Vec3 secondVec) {
                return firstVec.add(secondVec.scale(inverter));
            } else if (isSecondNumber) {
                return firstVec.add(TypeCoercion.toNumber(second) * inverter);
            }
        }

        return TypeCoercion.toString(first) + TypeCoercion.toString(second);
    }
}
