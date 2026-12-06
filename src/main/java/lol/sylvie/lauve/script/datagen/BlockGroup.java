package lol.sylvie.lauve.script.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lol.sylvie.lauve.script.datagen.definition.Definition;
import lol.sylvie.lauve.util.Constants;
import lol.sylvie.lauve.util.Id;

import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;

public abstract class BlockGroup {
    private final HashMap<Id, Definition> definitions = new HashMap<>();

    private final String namespace;
    protected final int[] color;

    protected BlockGroup(String namespace, int[] color) {
        this.namespace = namespace;
        this.color = color;
    }

    protected void define(Definition definition) {
        this.definitions.put(definition.getDescribes(), definition);
    }

    protected int index = 0;
    protected void resetOrder() {
        index = 0;
    }

    protected void defineInOrder(Definition.DefinitionBuilder builder) {
        define(builder.placement(index).build());
        index++;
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
