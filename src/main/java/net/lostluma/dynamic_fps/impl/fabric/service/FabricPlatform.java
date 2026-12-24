package net.lostluma.dynamic_fps.impl.fabric.service;

import net.lostluma.dynamic_fps.impl.fabric.Constants;
import net.fabricmc.loader.api.FabricLoader;
import net.ornithemc.osl.lifecycle.api.client.MinecraftClientEvents;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FabricPlatform implements Platform {
	@Override
	public Path getCacheDir() {
		Path base = FabricLoader.getInstance().getGameDir();
		return this.ensureDir(base.resolve(".cache").resolve(Constants.MOD_ID));
	}

	@Override
	public Path getConfigDir() {
		return FabricLoader.getInstance().getConfigDir();
	}

	@Override
	public boolean isDevelopmentEnvironment() {
		return FabricLoader.getInstance().isDevelopmentEnvironment();
	}

	@Override
	public void registerStartTickEvent(StartTickEvent event) {
		MinecraftClientEvents.TICK_START.register((minecraft) -> event.onStartTick());
	}

	private Path ensureDir(Path path) {
		try {
			Files.createDirectories(path);
		} catch (IOException e) {
            throw new RuntimeException("Failed to create Dynamic FPS directory.", e);
        }

		return path;
    }
}
