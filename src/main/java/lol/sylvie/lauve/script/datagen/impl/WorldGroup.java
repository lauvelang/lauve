package lol.sylvie.lauve.script.datagen.impl;

import com.catppuccin.Palette;
import lol.sylvie.lauve.script.datagen.BlockGroup;
import lol.sylvie.lauve.script.datagen.definition.Definition;
import lol.sylvie.lauve.script.datagen.definition.NodeShape;
import lol.sylvie.lauve.script.datagen.definition.part.InputPart;

import java.util.List;

public class WorldGroup extends BlockGroup {
    public WorldGroup() {
        super("world", Palette.MOCHA.blue().components());
    }

    private void initWorld() {
        startCategory("world");

        define(Definition.builder(id("setblock"))
                .label("setblock")
                .input("position", InputPart.Controller.ANY)
                .label("to")
                .input("block", InputPart.Controller.STRING, "ice"));

        define(Definition.builder(id("set_dimension"))
                .label("set_dimension")
                .option("dimension", List.of("overworld", "the_nether", "the_end"))); // TODO: make datagen
    }

    private void initEntity() {
        startCategory("entity");

        define(Definition.builder(id("teleport"))
                .label("teleport")
                .input("entity", InputPart.Controller.ANY)
                .label("to")
                .input("position", InputPart.Controller.ANY));

        define(Definition.builder(id("damage"))
                        .label("damage")
                        .input("entity", InputPart.Controller.ANY)
                        .label("by")
                        .input("amount", InputPart.Controller.NUMBER));

        define(Definition.builder(id("set_velocity"))
                .label("set")
                .input("entity", InputPart.Controller.ANY)
                .label("to")
                .input("velocity", InputPart.Controller.ANY));

        define(Definition.builder(id("add_velocity"))
                .label("push")
                .input("entity", InputPart.Controller.ANY)
                .label("by")
                .input("velocity", InputPart.Controller.ANY));

        define(Definition.builder(id("entity_position"))
                .shape(NodeShape.INPUT)
                .label("position")
                .input("entity", InputPart.Controller.ANY));
    }

    private void initPlayer() {
        startCategory("player");

        define(Definition.builder(id("list_players"))
                .shape(NodeShape.INPUT)
                .label("players"));

        define(Definition.builder(id("send_message"))
                .label("send")
                .input("message", InputPart.Controller.STRING)
                .label("to")
                .input("player", InputPart.Controller.ANY));
    }

    @Override
    public void init() {
        initWorld();
        initEntity();
        initPlayer();
    }
}
