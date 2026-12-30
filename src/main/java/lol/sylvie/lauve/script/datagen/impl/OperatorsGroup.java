package lol.sylvie.lauve.script.datagen.impl;

import com.catppuccin.Palette;
import lol.sylvie.lauve.script.datagen.BlockGroup;
import lol.sylvie.lauve.script.datagen.definition.Definition;
import lol.sylvie.lauve.script.datagen.definition.NodeShape;
import lol.sylvie.lauve.script.datagen.definition.part.InputPart;
import lol.sylvie.lauve.util.Id;

public class OperatorsGroup extends BlockGroup {
    public OperatorsGroup() {
        super("operator", Palette.MOCHA.green().components());
    }

    private void defineComparison(Id id, InputPart.Controller controller) {
        define(Definition.builder(id)
                .shape(NodeShape.INPUT)
                .input("first", controller, "1")
                .label("operand")
                .input("second", controller, "2"));
    }

    private void defineDualOperand(Id id) {
        define(Definition.builder(id)
                .shape(NodeShape.INPUT)
                .input("first", InputPart.Controller.NUMBER, "2")
                .label("operand")
                .input("second", InputPart.Controller.NUMBER, "2"));
    }

    private void initConditionals() {
        startCategory("conditionals");

        defineComparison(id("equals"), InputPart.Controller.ANY);
        defineComparison(id("less_than"), InputPart.Controller.NUMBER);
        defineComparison(id("greater_than"), InputPart.Controller.NUMBER);
        defineComparison(id("contains"), InputPart.Controller.ANY);

        defineComparison(id("and"), InputPart.Controller.BOOLEAN);
        defineComparison(id("or"), InputPart.Controller.BOOLEAN);

        define(Definition.builder(id("not"))
                .shape(NodeShape.INPUT)
                .label("not")
                .input("value", InputPart.Controller.ANY));
    }

    private void defineVecAccess(Id id) {
        define(Definition.builder(id)
                .shape(NodeShape.INPUT)
                .label("field")
                .input("vector", InputPart.Controller.ANY));
    }

    private void initMath() {
        startCategory("math");

        defineDualOperand(id("add"));
        defineDualOperand(id("subtract"));
        defineDualOperand(id("multiply"));
        defineDualOperand(id("divide"));
        defineDualOperand(id("modulo"));

        define(Definition.builder(id("random_number"))
                .shape(NodeShape.INPUT)
                .label("generate")
                .input("origin", InputPart.Controller.NUMBER, "1")
                .label("to")
                .input("bound", InputPart.Controller.NUMBER, "10"));

        define(Definition.builder(id("round"))
                .shape(NodeShape.INPUT)
                .label("round")
                .input("value", InputPart.Controller.NUMBER, "1.5"));

        define(Definition.builder(id("new_vec3"))
                .shape(NodeShape.INPUT)
                .label("vec")
                .xyz());

        defineVecAccess(id("vec3_x"));
        defineVecAccess(id("vec3_y"));
        defineVecAccess(id("vec3_z"));
    }

    @Override
    public void init() {
        // Conditionals
        initConditionals();

        // Math
        initMath();
    }
}
