package net.lostluma.dynamic_fps.impl.fabric.service;

public interface ModCompat {
	boolean isDisabled();

	boolean disableOverlayOptimization();

	static ModCompat getInstance() {
		return Services.MOD_COMPAT;
	}
}
