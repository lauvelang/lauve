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

    @Override
    public void init() {
        define(Definition.builder(id("list_players"))
                .shape(NodeShape.INPUT)
                .label("players")
                .build());

        define(Definition.builder(id("send_message"))
                .label("send")
                .input("message", InputPart.Controller.STRING)
                .label("to")
                .input("player", InputPart.Controller.ANY)
                .build());

        define(Definition.builder(id("teleport"))
                .label("teleport")
                .input("entity", InputPart.Controller.ANY)
                .label("to")
                .xyz()
                .build());

        define(Definition.builder(id("add_velocity"))
                .label("push")
                .input("entity", InputPart.Controller.ANY)
                .label("by")
                .xyz()
                .build());

        define(Definition.builder(id("set_velocity"))
                .label("set")
                .input("entity", InputPart.Controller.ANY)
                .label("to")
                .xyz()
                .build());

        define(Definition.builder(id("damage"))
                .label("damage")
                .input("entity", InputPart.Controller.ANY)
                .label("by")
                .input("amount", InputPart.Controller.NUMBER)
                .build());

        define(Definition.builder(id("setblock"))
                .label("setblock")
                .xyz()
                .label("to")
                .input("block", InputPart.Controller.STRING, "ice")
                .build());

        define(Definition.builder(id("set_dimension"))
                .label("set_dimension")
                .option("dimension", List.of("overworld", "the_nether", "the_end")) // TODO: make datagen
                .build());
    }
}
