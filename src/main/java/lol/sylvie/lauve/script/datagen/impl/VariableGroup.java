package lol.sylvie.lauve.script.datagen.impl;

import com.catppuccin.Palette;
import lol.sylvie.lauve.script.datagen.BlockGroup;
import lol.sylvie.lauve.script.datagen.definition.Definition;
import lol.sylvie.lauve.script.datagen.definition.NodeShape;
import lol.sylvie.lauve.script.datagen.definition.part.InputPart;
import lol.sylvie.lauve.script.operation.impl.variable.NewObjectOperation;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.DyeColor;

import java.awt.*;
import java.util.List;

public class VariableGroup extends BlockGroup {
    public VariableGroup() {
        super("variable", Palette.MOCHA.mauve().components());
    }

    private Definition.DefinitionBuilder setDefinition(String name) {
        return Definition.builder(id(name))
                .label("set")
                .input("key", InputPart.Controller.VARIABLE)
                .label("to")
                .input("value", InputPart.Controller.ANY, "0");
    }

    @Override
    public void init() {
        // variable things
        defineInOrder(setDefinition("set"));
        defineInOrder(setDefinition("set_global")
                .label("globally"));

        defineInOrder(Definition.builder(id("increment"))
                .label("increment")
                .input("key", InputPart.Controller.VARIABLE)
                .label("by")
                .input("amount", InputPart.Controller.NUMBER));

        defineInOrder(Definition.builder(id("get"))
                .shape(NodeShape.INPUT)
                .label("get")
                .input("key", InputPart.Controller.VARIABLE));


        defineInOrder(Definition.builder(id("new_object"))
                .shape(NodeShape.INPUT)
                .label("new")
                .option("type", NewObjectOperation.HANDLERS.keySet().stream().toList()));

        // list things
        String listCategory = "list";
        define(Definition.builder(id("append_list"))
                .category(listCategory)
                .label("add")
                .input("value", InputPart.Controller.ANY)
                .label("to")
                .input("list", InputPart.Controller.VARIABLE)
                .build());

        define(Definition.builder(id("append_list"))
                .category(listCategory)
                .label("add")
                .input("value", InputPart.Controller.ANY)
                .label("to")
                .input("list", InputPart.Controller.VARIABLE)
                .build());

        define(Definition.builder(id("set_list"))
                .category(listCategory)
                .label("set")
                .input("index", InputPart.Controller.NUMBER)
                .label("of")
                .input("list", InputPart.Controller.VARIABLE)
                .label("to")
                .input("value", InputPart.Controller.ANY)
                .build());

        define(Definition.builder(id("get_list"))
                .category(listCategory)
                .shape(NodeShape.INPUT)
                .label("get")
                .input("index", InputPart.Controller.NUMBER)
                .label("of")
                .input("list", InputPart.Controller.VARIABLE)
                .build());

        define(Definition.builder(id("size"))
                .category(listCategory)
                .shape(NodeShape.INPUT)
                .label("size")
                .input("object", InputPart.Controller.ANY)
                .build());


    }
}
