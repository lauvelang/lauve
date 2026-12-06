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

    private static final String CONDITIONAL = "conditional";
    private static final String MATH = "math";

    private void defineComparison(Id id, InputPart.Controller controller) {
        defineInOrder(Definition.builder(id)
                .category(CONDITIONAL)
                .shape(NodeShape.INPUT)
                .input("first", controller, "1")
                .label("operand")
                .input("second", controller, "2"));
    }

    private void defineDualOperand(Id id) {
        defineInOrder(Definition.builder(id)
                .category(MATH)
                .shape(NodeShape.INPUT)
                .input("first", InputPart.Controller.NUMBER, "2")
                .label("operand")
                .input("second", InputPart.Controller.NUMBER, "2"));
    }

    @Override
    public void init() {
        // Conditionals
        defineComparison(id("equals"), InputPart.Controller.ANY);
        defineComparison(id("less_than"), InputPart.Controller.NUMBER);
        defineComparison(id("greater_than"), InputPart.Controller.NUMBER);
        defineComparison(id("contains"), InputPart.Controller.ANY);

        defineComparison(id("and"), InputPart.Controller.BOOLEAN);
        defineComparison(id("or"), InputPart.Controller.BOOLEAN);

        defineInOrder(Definition.builder(id("not"))
                .category(CONDITIONAL)
                .shape(NodeShape.INPUT)
                .label("not")
                .input("value", InputPart.Controller.ANY));

        // Math
        resetOrder();

        defineDualOperand(id("add"));
        defineDualOperand(id("subtract"));
        defineDualOperand(id("multiply"));
        defineDualOperand(id("divide"));
        defineDualOperand(id("modulo"));

        defineInOrder(Definition.builder(id("random_number"))
                .category(MATH)
                .shape(NodeShape.INPUT)
                .label("generate")
                .input("origin", InputPart.Controller.NUMBER, "1")
                .label("to")
                .input("bound", InputPart.Controller.NUMBER, "10"));

        defineInOrder(Definition.builder(id("round"))
                .category(MATH)
                .shape(NodeShape.INPUT)
                .label("round")
                .input("value", InputPart.Controller.NUMBER, "1.5"));
    }
}
