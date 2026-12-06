package lol.sylvie.lauve.script.runtime.interpreter;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.CommandNode;
import lol.sylvie.lauve.events.api.Event;
import lol.sylvie.lauve.script.runtime.Runtime;
import lol.sylvie.lauve.script.runtime.script.Node;
import lol.sylvie.lauve.script.runtime.script.Script;
import lol.sylvie.lauve.util.Constants;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import java.util.HashMap;
import java.util.Stack;

// Interpreter context
public class Context {
    @Getter
    private final Script script;

    @Getter
    private final Event event;

    @Setter
    private Node working;

    @Getter
    @Setter
    private CommandContext<CommandSourceStack> commandContext;

    @Setter
    private ServerLevel level;

    @Getter
    private final Stack<ArgumentBuilder<CommandSourceStack, ?>> workingCommand = new Stack<>();

    private String loggerPrefix;

    public Context(Script script, Event event) {
        this.script = script;
        this.loggerPrefix = String.format("[%s] ", script.getFile().getName());
        this.event = event;
    }

    public Context(Script script) {
        this(script, null);
    }

    private final HashMap<String, Object> locals = new HashMap<>();

    public Object getLocal(String name) {
        return locals.get(name);
    }

    public void setLocal(String name, Object value) {
        locals.put(name, value);
    }

    public Object getVariable(String name) {
        Object local = this.getLocal(name);
        if (local != null) return local;

        return Runtime.getGlobal(name);
    }

    public void setVariable(String name, Object value, boolean global) {
        if (global) {
            Runtime.setGlobal(name, value);
        } else {
            this.setLocal(name, value);
        }
    }

    public MinecraftServer getServer() {
        return Runtime.getServer();
    }

    public ServerLevel getLevel() {
        if (level == null) {
            level = this.getServer().overworld();
        }
        return level;
    }

    public void log(String text, Object... args) {
        Constants.LOGGER.info(loggerPrefix + text, args);
    }

    public void warn(String text, Object... args) {
        Constants.LOGGER.warn(loggerPrefix + text, args);
    }

}
