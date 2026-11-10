package lol.sylvie.lauve.script.operation.impl.world;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.Map;

public class TeleportOperation extends Operation {
    public TeleportOperation() {
        super("teleport");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        List<Entity> entities = listOfOneOrMore(context, args, "entity", Entity.class);

        entities.forEach(entity -> {
            entity.teleportTo(
                    number(context, args, "x"),
                    number(context, args, "y"),
                    number(context, args, "z"));
        });

        return null;
    }
}
