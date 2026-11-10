package lol.sylvie.lauve.script.operation.impl.world;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import net.minecraft.server.MinecraftServer;

import java.util.Map;

public class ListPlayersOperation extends Operation {
    public ListPlayersOperation() {
        super("list_players");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        MinecraftServer server = context.getServer();
        return server.getPlayerList().getPlayers();
    }
}
