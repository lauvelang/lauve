package lol.sylvie.lauve.script.datagen.impl;

import com.catppuccin.Palette;
import lol.sylvie.lauve.script.datagen.BlockGroup;
import lol.sylvie.lauve.script.datagen.definition.Definition;
import lol.sylvie.lauve.script.datagen.definition.NodeShape;
import lol.sylvie.lauve.script.datagen.definition.part.InputPart;
import lol.sylvie.lauve.script.operation.impl.variable.NewObjectOperation;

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
        define(setDefinition("set"));
        define(setDefinition("set_global")
                .label("globally"));

        define(Definition.builder(id("increment"))
                .label("increment")
                .input("key", InputPart.Controller.VARIABLE)
                .label("by")
                .input("amount", InputPart.Controller.NUMBER));

        define(Definition.builder(id("get"))
                .shape(NodeShape.INPUT)
                .label("get")
                .input("key", InputPart.Controller.VARIABLE));

        define(Definition.builder(id("new_object"))
                .shape(NodeShape.INPUT)
                .label("new")
                .option("type", NewObjectOperation.HANDLERS.keySet().stream().toList()));

        // list things
        startCategory("list");

        define(Definition.builder(id("append_list"))
                .label("add")
                .input("value", InputPart.Controller.ANY)
                .label("to")
                .input("list", InputPart.Controller.VARIABLE));

        define(Definition.builder(id("remove_list"))
                .label("remove")
                .input("value", InputPart.Controller.ANY)
                .label("from")
                .input("list", InputPart.Controller.VARIABLE));

        define(Definition.builder(id("append_list"))
                .label("add")
                .input("value", InputPart.Controller.ANY)
                .label("to")
                .input("list", InputPart.Controller.VARIABLE));

        define(Definition.builder(id("set_list"))
                .label("set")
                .input("index", InputPart.Controller.NUMBER)
                .label("of")
                .input("list", InputPart.Controller.VARIABLE)
                .label("to")
                .input("value", InputPart.Controller.ANY));

        define(Definition.builder(id("get_list"))
                .shape(NodeShape.INPUT)
                .label("get")
                .input("index", InputPart.Controller.NUMBER)
                .label("of")
                .input("list", InputPart.Controller.VARIABLE));

        define(Definition.builder(id("size"))
                .shape(NodeShape.INPUT)
                .label("size")
                .input("object", InputPart.Controller.ANY));
    }
}
