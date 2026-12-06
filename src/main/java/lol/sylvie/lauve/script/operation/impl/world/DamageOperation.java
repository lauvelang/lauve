package lol.sylvie.lauve.script.operation.impl.world;

import lol.sylvie.lauve.script.operation.Operation;
import lol.sylvie.lauve.script.runtime.interpreter.Context;
import lol.sylvie.lauve.script.runtime.script.Argument;
import lol.sylvie.lauve.script.runtime.script.Node;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.Map;

public class DamageOperation extends Operation {
    public DamageOperation() {
        super("damage");
    }

    @Override
    public Object operate(Context context, Node node, Map<String, Argument> args) {
        List<LivingEntity> entities = listOfOneOrMore(context, args, "entity", LivingEntity.class);
        double damage = number(context, args, "amount");

        if (damage > 0) {
            entities.forEach(entity -> entity.hurtServer(
                    (ServerLevel) entity.level(),
                    entity.level().damageSources().generic(),
                    (float) damage
            ));
        } else {
            entities.forEach(entity -> entity.heal((float) -damage));
        }


        return null;
    }
}
