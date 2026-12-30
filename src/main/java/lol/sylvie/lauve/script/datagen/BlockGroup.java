package lol.sylvie.lauve.script.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lol.sylvie.lauve.script.datagen.definition.Definition;
import lol.sylvie.lauve.util.Id;
import lombok.Setter;

import java.util.HashMap;

public abstract class BlockGroup {
    private final HashMap<Id, Definition> definitions = new HashMap<>();

    private final String namespace;
    protected final int[] color;

    protected BlockGroup(String namespace, int[] color) {
        this.namespace = namespace;
        this.workingCategory = namespace;
        this.color = color;
    }

    private void define(Definition definition) {
        this.definitions.put(definition.getDescribes(), definition);
    }

    protected int workingIndex = 0;
    protected void resetOrder() {
        workingIndex = 0;
    }

    @Setter
    protected String workingCategory;

    protected void startCategory(String key) {
        resetOrder();
        setWorkingCategory(key);
    }

    protected void define(Definition.DefinitionBuilder builder) {
        builder.placement(workingIndex);
        builder.category(workingCategory);

        define(builder.build());
        workingIndex++;
    }

    protected Id id(String path) {
        return new Id(this.namespace, path);
    }

    public void write(JsonObject object) {
        JsonObject root = new JsonObject();

        JsonArray color = new JsonArray();
        color.add(this.color[0]);
        color.add(this.color[1]);
        color.add(this.color[2]);
        root.add("_color", color);

        this.init();
        definitions.forEach((id, definition) -> {
            JsonObject serialized = definition.toJson();
            root.add(id.path(), serialized);
        });

        object.add(this.namespace, root);
    }

    public abstract void init();
}
