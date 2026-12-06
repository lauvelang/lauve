package lol.sylvie.lauve.script.datagen.definition;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lol.sylvie.lauve.script.datagen.JsonSerializable;
import lol.sylvie.lauve.script.datagen.definition.part.*;
import lol.sylvie.lauve.util.Id;
import lombok.Builder;
import lombok.Getter;
import lombok.Singular;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Builder(builderMethodName = "")
public class Definition implements JsonSerializable {
    @Getter
    private final Id describes;

    @Builder.Default
    private NodeShape shape = NodeShape.NORMAL;

    @Singular("part")
    private List<Part> parts;

    @Builder.Default
    private int substacks = 0;

    @Builder.Default
    private int placement = 0;

    @Builder.Default
    private String category = null;

    @Builder.Default
    private boolean hidden = false;

    @Override
    public JsonObject toJson() {
        JsonObject root = new JsonObject();

        if (substacks > 0) root.addProperty("substacks", this.substacks);
        root.addProperty("placement", this.placement);
        root.addProperty("shape", this.shape.name().toLowerCase(Locale.ROOT));

        if (category != null) root.addProperty("category", category);
        if (hidden) root.addProperty("hidden", true);

        JsonArray array = new JsonArray();
        this.parts.forEach(part -> array.add(part.toJson()));
        root.add("description", array);

        return root;
    }

    public static DefinitionBuilder builder(Id id) {
        return new DefinitionBuilder().describes(id);
    }

    public static class DefinitionBuilder {
        public DefinitionBuilder label(String id) {
            return this.part(new LabelPart(id));
        }

        public DefinitionBuilder label(String id, int stack) {
            return this.part(new LabelPart(id, stack));
        }

        public DefinitionBuilder input(String id, InputPart.Controller controller, @Nullable String sample) {
            return this.part(new InputPart(id, controller, sample));
        }

        public DefinitionBuilder input(String id, InputPart.Controller controller) {
            return this.input(id, controller, null);
        }

        public DefinitionBuilder xyz(@Nullable String prefix) {
            if (prefix == null) prefix = "";
            return this.input(prefix + "x", InputPart.Controller.NUMBER, "0")
                    .input(prefix + "y", InputPart.Controller.NUMBER, "100")
                    .input(prefix + "z", InputPart.Controller.NUMBER, "0");
        }

        public DefinitionBuilder xyz() {
            return this.xyz(null);
        }

        public DefinitionBuilder option(String id, List<String> options) {
            return this.part(new OptionPart(id, options));
        }

        public DefinitionBuilder template(String id, Id opcode, Map<String, Object> args) {
            return this.part(new TemplatePart(id, opcode, args));
        }

        public DefinitionBuilder template(Id opcode, Map<String, Object> args) {
            return this.template(String.format("template_%s_%s", opcode.namespace(), opcode.path()), opcode, args);
        }
    }
}