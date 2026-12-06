package lol.sylvie.lauve.script.operation.impl.world;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.commands.SetBlockCommand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;
import java.util.Optional;

public class SetBlockOperation extends Operation {
    public SetBlockOperation() {
        super("setblock");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        Identifier blockId = identifier(context, args, "block");
        Optional<Holder.Reference<Block>> blockReference = BuiltInRegistries.BLOCK.get(blockId);
        Block block = blockReference.map(Holder.Reference::value).orElse(Blocks.STONE);

        int x = integer(context, args, "x");
        int y = integer(context, args, "y");
        int z = integer(context, args, "z");

        context.getLevel().setBlock(new BlockPos(x, y, z), block.defaultBlockState(), 2 | 256);
        return null;
    }
}
