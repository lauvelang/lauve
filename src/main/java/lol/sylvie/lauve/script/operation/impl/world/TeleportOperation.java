package lol.sylvie.lauve.script.operation.impl.world;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class TeleportOperation extends Operation {
    public TeleportOperation() {
        super("teleport");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        forEachOfMultiple(context, args, "entity", Entity.class, entity -> {
            entity.teleportTo(
                    context.getLevel(),
                    number(context, args, "x"),
                    number(context, args, "y"),
                    number(context, args, "z"),
                    Set.of(),
                    entity.getYRot(),
                    entity.getXRot(),
                    false);
        });

        return null;
    }
}
