package lol.sylvie.lauve.script.operation;

import lol.sylvie.lauve.events.LauveEvents;
import lol.sylvie.lauve.script.operation.impl.command.ArgumentAccessOperation;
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
        register(AddOperation::new);
        register(SubtractOperation::new);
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

        // Variables
        register(new SetOperation("set", false));
        register(new SetOperation("set_global", true));
        register(GetOperation::new);
        register(IncrementOperation::new);
        register(NewObjectOperation::new);

        register(SizeOperation::new);
        register(AppendListOperation::new);
        register(GetListOperation::new);
        register(SetListOperation::new);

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
        register(LoadOperation::new);

        // World
        register(ListPlayersOperation::new);
        register(SendMessageOperation::new);
        register(AddVelocityOperation::new);
        register(SetVelocityOperation::new);
        register(TeleportOperation::new);
        register(DamageOperation::new);
        register(SetBlockOperation::new);
        register(SetDimensionOperation::new);

        // Command
        register(RegisterCommandOperation::new);
        register(RegisterArgumentOperation::new);
        register(ArgumentAccessOperation::new);
    }
}
