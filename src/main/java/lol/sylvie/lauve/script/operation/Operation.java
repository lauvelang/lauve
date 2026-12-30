package lol.sylvie.lauve.script.operation;

import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import lol.sylvie.lauve.script.types.TypeCoercion;
import lol.sylvie.lauve.util.*;
import lombok.Getter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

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
        Operation operation = inner == null ? null : inner.operation();
        return operation == null ? null : operation.operate(context, inner, inner.args());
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

    protected static Vec3 xyz(Context context, Map<String, Argument> args, @Nullable String prefix) {
        if (prefix == null) prefix = "";
        double x = integer(context, args, prefix + "x");
        double y = integer(context, args, prefix + "y");
        double z = integer(context, args, prefix + "z");
        return new Vec3(x, y, z);
    }

    protected static Vec3 xyz(Context context, Map<String, Argument> args) {
        return xyz(context, args, null);
    }

    protected static Vec3 vec3(Context context, Map<String, Argument> args, String key) {
        Object object = object(context, args, key);
        if (object instanceof Vec3 vec3) return vec3;
        return Vec3.ZERO;
    }

    protected static Integer integer(Context context, Map<String, Argument> args, String key) {
        return number(context, args, key).intValue();
    }

    protected static Boolean bool(Context context, Map<String, Argument> args, String key) {
        return TypeCoercion.toBool(object(context, args, key));
    }

    protected static Collection<Object> collection(Context context, Map<String, Argument> args, String key) {
        return objectOfType(context, args, key, Collection.class);
    }


    @SuppressWarnings("unchecked")
    protected static <T> Collection<T> oneOrMore(Context context, Map<String, Argument> args, String key, Class<T> targetClass) {
        Object object = object(context, args, key);
        if (targetClass.isAssignableFrom(object.getClass()))
            return List.of((T) object);

        if (object instanceof Collection<?> collection)
            return collection.stream()
                    .filter(o -> o != null && targetClass.isAssignableFrom(o.getClass()))
                    .map(targetClass::cast)
                    .toList();

        return List.of();
    }

    protected static <T> void forEachOfMultiple(Context context, Map<String, Argument> args, String key, Class<T> targetClass, Consumer<T> action) {
        oneOrMore(context, args, key, targetClass).forEach(action);
    }

    protected static List<Object> list(Context context, Map<String, Argument> args, String key) {
        Collection<Object> collection = collection(context, args, key);
        if (collection == null) return null;

        if (collection instanceof List<Object> list)
            return list;

        return List.copyOf(collection);
    }

    protected static Entity entity(Context context, Map<String, Argument> args, String key) {
        return objectOfType(context, args, key, Entity.class);
    }

    protected static ServerPlayer player(Context context, Map<String, Argument> args, String key) {
        return objectOfType(context, args, key, ServerPlayer.class);
    }

    protected static Collection<ServerPlayer> players(Context context, Map<String, Argument> args, String key) {
        return oneOrMore(context, args, key, ServerPlayer.class);
    }

    protected static Identifier identifier(Context context, Map<String, Argument> args, String key) {
        String string = string(context, args, key);
        return Identifier.tryParse(string);
    }

    public abstract Object operate(Context context, Node node, Map<String, Argument> args);
}
