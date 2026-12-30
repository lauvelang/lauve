package lol.sylvie.lauve.script.datagen.impl;

import com.catppuccin.Palette;
import lol.sylvie.lauve.script.datagen.BlockGroup;
import lol.sylvie.lauve.script.datagen.definition.Definition;
import lol.sylvie.lauve.script.datagen.definition.NodeShape;
import lol.sylvie.lauve.script.datagen.definition.part.InputPart;
import lol.sylvie.lauve.util.RuntimeCommands;

import java.util.List;

public class CommandGroup extends BlockGroup {
    public CommandGroup() {
        super("command", Palette.MOCHA.red().components());
    }

    @Override
    public void init() {
        define(Definition.builder(id("register"))
                .label("register")
                .input("name", InputPart.Controller.STRING)
                .substacks(2));

        List<String> types = RuntimeCommands.ARGUMENT_TYPES.keySet().stream().toList();
        define(Definition.builder(id("argument"))
                .label("with_arg")
                .input("name", InputPart.Controller.STRING)
                .option("type", types));

        define(Definition.builder(id("accessor"))
                .shape(NodeShape.INPUT)
                .label("argument")
                .input("name", InputPart.Controller.STRING));

        define(Definition.builder(id("player"))
                .shape(NodeShape.INPUT)
                .label("player"));
    }
}
