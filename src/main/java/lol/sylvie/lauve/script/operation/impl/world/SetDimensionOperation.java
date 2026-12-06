package lol.sylvie.lauve.script.operation.impl.world;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;

import java.util.Map;

public class SetDimensionOperation extends Operation {
    public SetDimensionOperation() {
        super("set_dimension");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        Identifier dimensionName = identifier(context, args, "dimension");
        ServerLevel level = context.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, dimensionName));
        context.setLevel(level);

        return null;
    }
}
