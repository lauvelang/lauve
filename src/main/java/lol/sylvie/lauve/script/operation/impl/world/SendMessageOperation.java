package lol.sylvie.lauve.script.operation.impl.world;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public class SendMessageOperation extends Operation {
    public SendMessageOperation() {
        super("send_message");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        Collection<ServerPlayer> players = oneOrMore(context, args, "player", ServerPlayer.class);
        if (players == null) return null;

        String message = string(context, args, "message");
        players.forEach(player -> {
            player.sendSystemMessage(Component.literal(message));
        });

        return null;
    }
}
