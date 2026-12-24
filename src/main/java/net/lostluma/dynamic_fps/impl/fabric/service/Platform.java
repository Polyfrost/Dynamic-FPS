package net.lostluma.dynamic_fps.impl.fabric.service;

import java.nio.file.Path;

public interface Platform {
	Path getCacheDir();
	Path getConfigDir();
	boolean isDevelopmentEnvironment();

	void registerStartTickEvent(StartTickEvent event);

	@FunctionalInterface
	interface StartTickEvent {
		void onStartTick();
	}

	static Platform getInstance() {
		return Services.PLATFORM;
	}
}
