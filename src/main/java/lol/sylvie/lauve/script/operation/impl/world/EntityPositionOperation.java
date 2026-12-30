package lol.sylvie.lauve.script.operation.impl.world;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.Map;

public class EntityPositionOperation extends Operation {
    public EntityPositionOperation() {
        super("entity_position");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        Entity entity = entity(context, args, "entity");
        return entity == null ? Vec3.ZERO : entity.position();
    }
}
