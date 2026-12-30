package lol.sylvie.lauve.script.operation.impl.world;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class TeleportOperation extends Operation {
    public TeleportOperation() {
        super("teleport");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        Vec3 pos = vec3(context, args, "position");

        forEachOfMultiple(context, args, "entity", Entity.class, entity -> {
            entity.teleportTo(
                    context.getLevel(),
                    pos.x(),
                    pos.y(),
                    pos.z(),
                    Set.of(),
                    entity.getYRot(),
                    entity.getXRot(),
                    false);
        });

        return null;
    }
}
