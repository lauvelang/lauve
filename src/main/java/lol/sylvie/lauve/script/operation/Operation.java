package lol.sylvie.lauve.script.operation;

import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import lol.sylvie.lauve.script.types.TypeCoercion;
import lol.sylvie.lauve.util.*;
import lombok.Getter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.Map;

@Getter
public abstract class Operation extends IdentifiedObject {
    public Operation(Id id) {
        super(id);
    }

    public Operation(String name) {
        super(name);
    }

    protected static Object object(Context context, Argument argument) {
        if (argument == null) return null;
        if (argument.isComputed()) {
            return argument.computed();
        }

        Node inner = context.getScript().getNode(argument.references());
        Operation operation = inner.operation();
        return operation.operate(context, inner, inner.args());
    }

    protected static Object object(Context context, Map<String, Argument> args, String key) {
        return object(context, args.get(key));
    }

    protected static <T> T objectOfType(Context context, Map<String, Argument> args, String key, Class<T> targetClass) {
        Object object = object(context, args, key);
        Class<?> objectClass = object.getClass();
        if (targetClass.isAssignableFrom(objectClass)) {
            return targetClass.cast(object);
        }
        return null;
    }

    protected static Node node(Context context, Map<String, Argument> args, String key) {
        String reference = string(context, args, key);
        return context.getScript().getNode(reference);
    }

    protected static Node substack(Context context, Map<String, Argument> args, int n) {
        return node(context, args, Constants.SUBSTACK_PREFIX + n);
    }

    protected static String string(Context context, Map<String, Argument> args, String key) {
        return TypeCoercion.toString(object(context, args, key));
    }

    protected static Double number(Context context, Map<String, Argument> args, String key) {
        return TypeCoercion.toNumber(object(context, args, key));
    }

    protected static Integer integer(Context context, Map<String, Argument> args, String key) {
        return number(context, args, key).intValue();
    }

    protected static Boolean bool(Context context, Map<String, Argument> args, String key) {
        return TypeCoercion.toBool(object(context, args, key));
    }

    protected static List<Object> list(Context context, Map<String, Argument> args, String key) {
        return objectOfType(context, args, key, List.class);
    }

    @SuppressWarnings("unchecked")
    protected static <T> List<T> listOfOneOrMore(Context context, Map<String, Argument> args, String key, Class<T> targetClass) {
        Object object = object(context, args, key);
        if (targetClass.isAssignableFrom(object.getClass()))
            return List.of((T) object);

        if (object instanceof List<?> list)
            return list.stream()
                    .filter(o -> o != null && targetClass.isAssignableFrom(o.getClass()))
                    .map(targetClass::cast)
                    .toList();

        return List.of();
    }

    protected static Entity entity(Context context, Map<String, Argument> args, String key) {
        return objectOfType(context, args, key, Entity.class);
    }

    protected static ServerPlayer player(Context context, Map<String, Argument> args, String key) {
        return objectOfType(context, args, key, ServerPlayer.class);
    }

    protected static List<ServerPlayer> players(Context context, Map<String, Argument> args, String key) {
        return listOfOneOrMore(context, args, key, ServerPlayer.class);
    }

    public abstract Object operate(Context context, Node node, Map<String, Argument> args);
}
