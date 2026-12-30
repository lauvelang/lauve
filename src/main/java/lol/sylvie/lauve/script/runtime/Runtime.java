package lol.sylvie.lauve.script.runtime;

import lol.sylvie.lauve.script.runtime.script.Script;
import lol.sylvie.lauve.util.Constants;
import lombok.Getter;
import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.stream.Stream;

public class Runtime {
    private static final HashMap<String, Object> globals = new HashMap<>();
    @Getter
    private static final HashSet<Script> scripts = new HashSet<>();
    private static Path searchDirectory = Path.of("./lauve");

    @Getter
    private static MinecraftServer server;

    public static Object getGlobal(String name) {
        return globals.get(name);
    }

    public static void setGlobal(String name, Object value) {
        globals.put(name, value);
    }

    public static void setSearchDirectory(Path searchDirectory) {
        Runtime.searchDirectory = searchDirectory;
    }

    public static void setServer(MinecraftServer server) {
        Runtime.server = server;
    }

    public static void loadScript(Script script) {
        try {
            script.loadFromDisk();
            scripts.add(script);
            script.run();
        } catch (RuntimeException e) {
            Constants.LOGGER.error("Couldn't load script {}", script.getFile().getName(), e);
            scripts.remove(script);
        }
    }

    public static void unloadScript(Script script) {
        script.unload();
        scripts.remove(script);
    }

    public static void unloadAll() {
        scripts.forEach(Script::unload);
        scripts.clear();
    }

    public static void loadAll() {
        try (Stream<Path> files = Files.list(searchDirectory)) {
            files.forEach((path) -> {
                Script script = new Script(path.toFile());
                Runtime.loadScript(script);
            });
        } catch (IOException e) {
            throw new RuntimeException("Couldn't list scripts to load", e);
        }
    }

    public static void reloadAll() {
        try {
        unloadAll(); } catch (Exception e) {
            e.printStackTrace();
        }
        loadAll();
    }
}
