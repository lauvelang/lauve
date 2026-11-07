package lol.sylvie.lauve;

import lol.sylvie.lauve.command.LauveCommand;
import lol.sylvie.lauve.script.runtime.MinecraftEntrypoint;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.resources.Identifier;

import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Lauve implements ModInitializer {
	public static final String MOD_ID = "lauve";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Hello Fabric world!");
		LauveCommand.init();

		ServerLifecycleEvents.SERVER_STARTED.register(server -> MinecraftEntrypoint.init());
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
