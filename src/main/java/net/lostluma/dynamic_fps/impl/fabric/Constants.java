package net.lostluma.dynamic_fps.impl.fabric;

import net.lostluma.dynamic_fps.impl.fabric.service.Platform;

public class Constants {
	// Meta
	public static final String MOD_ID = "dynamic_fps";
	public static final boolean DEBUG = Platform.getInstance().isDevelopmentEnvironment();

	// Miscellaneous

	// Minimum limit, for lower FPS we cancel frames
	public static final int MIN_FRAME_RATE_LIMIT = 15;
	// Minecraft considers limits >=260 as unlimited
	public static final int NO_FRAME_RATE_LIMIT = 260;
	// Default frame rate limit on all title screens
	public static final int TITLE_FRAME_RATE_LIMIT = 60;
}
