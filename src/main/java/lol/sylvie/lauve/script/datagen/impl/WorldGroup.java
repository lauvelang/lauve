package lol.sylvie.lauve.script.datagen.impl;

import com.catppuccin.Palette;
import lol.sylvie.lauve.script.datagen.BlockGroup;
import lol.sylvie.lauve.script.datagen.definition.Definition;
import lol.sylvie.lauve.script.datagen.definition.NodeShape;
import lol.sylvie.lauve.script.datagen.definition.part.InputPart;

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
                .input("x", InputPart.Controller.NUMBER)
                .input("y", InputPart.Controller.NUMBER)
                .input("z", InputPart.Controller.NUMBER)
                .build());
    }
}
