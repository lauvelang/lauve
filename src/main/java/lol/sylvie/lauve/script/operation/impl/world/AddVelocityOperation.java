package lol.sylvie.lauve.script.operation.impl.world;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class AddVelocityOperation extends Operation {
    public AddVelocityOperation() {
        super("add_velocity");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        Vec3 vec = vec3(context, args, "velocity");
        forEachOfMultiple(context, args, "entity", Entity.class, entity -> {
            entity.push(vec);
            entity.syncVelocity = true;
        });

        return null;
    }
}
