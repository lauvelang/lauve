package lol.sylvie.lauve.script.runtime;

import lombok.SneakyThrows;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;

import java.nio.file.Files;
import java.nio.file.Path;

public class MinecraftEntrypoint {
    @SneakyThrows
    public static void init(MinecraftServer server) {
        Path folder = FabricLoader.getInstance().getGameDir().resolve("lauve");
        if (!Files.exists(folder)) Files.createDirectory(folder);

        Runtime.setSearchDirectory(folder);
        Runtime.setServer(server);
        Runtime.loadAll();
    }
}
