package lol.sylvie.lauve.script.runtime;

import lol.sylvie.lauve.script.runtime.script.Script;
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
        script.loadFromDisk();
        scripts.add(script);
        script.run();
    }

    public static void unloadScript(Script script) {
        script.unregisterListeners();
        scripts.remove(script);
    }

    public static void unloadAll() {
        scripts.forEach(Script::unregisterListeners);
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
        unloadAll();
        loadAll();
    }
}
