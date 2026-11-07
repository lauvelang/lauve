package lol.sylvie.lauve.script.runtime;

import lombok.SneakyThrows;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class MinecraftEntrypoint {
    @SneakyThrows
    public static void init() {
        Path folder = FabricLoader.getInstance().getGameDir().resolve("lauve");
        if (!Files.exists(folder)) Files.createDirectory(folder);

        Runtime.setSearchDirectory(folder);
        Runtime.loadAll();
    }
}
