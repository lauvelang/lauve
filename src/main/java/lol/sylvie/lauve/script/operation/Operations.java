package lol.sylvie.lauve.script.operation;

import lol.sylvie.lauve.events.LauveEvents;
import lol.sylvie.lauve.script.operation.impl.command.ArgumentAccessOperation;
import lol.sylvie.lauve.script.operation.impl.command.CommandPlayerOperation;
import lol.sylvie.lauve.script.operation.impl.command.RegisterArgumentOperation;
import lol.sylvie.lauve.script.operation.impl.command.RegisterCommandOperation;
import lol.sylvie.lauve.script.operation.impl.operator.*;
import lol.sylvie.lauve.script.operation.impl.control.*;
import lol.sylvie.lauve.script.operation.impl.debug.LogOperation;
import lol.sylvie.lauve.script.operation.impl.event.EventAccessOperation;
import lol.sylvie.lauve.script.operation.impl.event.EventStartOperation;
import lol.sylvie.lauve.script.operation.impl.variable.*;
import lol.sylvie.lauve.script.operation.impl.world.*;
import lol.sylvie.lauve.util.Id;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.function.Supplier;

public class Operations {
    private static final HashMap<Id, Operation> operations = new HashMap<>();

    private static void register(Operation operation) {
        operations.put(operation.getId(), operation);
    }

    private static void register(Supplier<Operation> operationSupplier) {
        register(operationSupplier.get());
    }

    public static Operation get(Id key) {
        return operations.get(key);
    }

    static {
        // Debug
        register(LogOperation::new);

        // Operations
        register(new AddOperation("add", false));
        register(new AddOperation("subtract", true));
        register(MultiplyOperation::new);
        register(DivideOperation::new);
        register(ModuloOperation::new);

        register(RandomNumberOperation::new);
        register(RoundOperation::new);

        register(NotOperation::new);
        register(EqualsOperation::new);
        register(LessThanOperation::new);
        register(GreaterThanOperation::new);
        register(ContainsOperation::new);

        register(AndOperation::new);
        register(OrOperation::new);

        register(NewVec3Operation::new);
        register(new FieldVec3Operation("vec3_x", Vec3::x));
        register(new FieldVec3Operation("vec3_y", Vec3::y));
        register(new FieldVec3Operation("vec3_z", Vec3::z));

        // Variables
        register(new SetVariableOperation("set", false));
        register(new SetVariableOperation("set_global", true));
        register(GetVariableOperation::new);
        register(IncrementOperation::new);
        register(NewObjectOperation::new);

        register(SizeOperation::new);
        register(AppendCollectionOperation::new);
        register(RemoveCollectionOperation::new);
        register(GetCollectionOperation::new);
        register(SetCollectionOperation::new);

        // Event
        register(EventAccessOperation::new);
        LauveEvents.EVENTS.forEach((name, _) -> {
            register(new EventStartOperation(name));
        });

        // Control
        register(IfOperation::new);
        register(IfElseOperation::new);
        register(WhileOperation::new);
        register(RepeatOperation::new);
        register(ForEachOperation::new);
        register(LoadOperation::new);

        // World
        register(ListPlayersOperation::new);
        register(SendMessageOperation::new);
        register(AddVelocityOperation::new);
        register(SetVelocityOperation::new);
        register(EntityPositionOperation::new);
        register(TeleportOperation::new);
        register(DamageOperation::new);
        register(SetBlockOperation::new);
        register(SetDimensionOperation::new);

        // Command
        register(RegisterCommandOperation::new);
        register(RegisterArgumentOperation::new);
        register(ArgumentAccessOperation::new);
        register(CommandPlayerOperation::new);
    }
}
