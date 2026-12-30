package lol.sylvie.lauve.script.datagen.impl;

import com.catppuccin.Palette;
import lol.sylvie.lauve.script.datagen.BlockGroup;
import lol.sylvie.lauve.script.datagen.definition.Definition;
import lol.sylvie.lauve.script.datagen.definition.NodeShape;
import lol.sylvie.lauve.script.datagen.definition.part.InputPart;
import lol.sylvie.lauve.util.Id;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.DyeColor;

import java.awt.*;

// funny name
public class ControlGroup extends BlockGroup {
    public ControlGroup() {
        super("control", Palette.MOCHA.peach().components());
    }

    protected void defineConditional(Id id) {
        define(Definition.builder(id)
                .substacks(1)
                .label("control")
                .input("condition", InputPart.Controller.BOOLEAN, "true"));
    }

    @Override
    public void init() {
        // Entrypoint
        define(Definition.builder(id("load"))
                .shape(NodeShape.START)
                .label("label"));

        // Conditionals
        startCategory("conditionals");

        defineConditional(id("if"));
        define(Definition.builder(id("ifelse"))
                .substacks(2)
                .label("if")
                .input("condition", InputPart.Controller.BOOLEAN, "true")
                .label("else", 1));

        // Loops
        startCategory("loops");

        defineConditional(id("while"));

        define(Definition.builder(id("repeat"))
                .substacks(1)
                .label("repeat")
                .input("i", InputPart.Controller.NUMBER, "10"));

        define(Definition.builder(id("for_each"))
                .substacks(1)
                .label("for")
                .input("key", InputPart.Controller.STRING)
                .label("in")
                .input("collection", InputPart.Controller.ANY));
    }
}
