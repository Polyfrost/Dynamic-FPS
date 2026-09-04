package net.lostluma.dynamic_fps.impl.fabric.feature.state;

import net.lostluma.dynamic_fps.impl.fabric.config.option.GraphicsState;
import net.minecraft.client.options.GameOptions;

/*
 * Helper for saving, overriding, and re-applying vanilla options.
 *
 * Different power states may be configured to use different graphics settings.
 */
public class OptionHolder {
	private static int cloudRenderMode;
	private static int ambientOcclusion;
	private static int particles;
	private static boolean entityShadows;
	private static boolean fancyGraphics;

	/*
	 * Create an in-memory copy of current vanilla graphics options.
	 *
	 * This MUST be called while graphics options have not been changed yet.
	 */
	public static void copyOptions(GameOptions options) {
		cloudRenderMode = options.cloudRenderMode;
		ambientOcclusion = options.ambientOcclusion;
		particles = options.particles;
		entityShadows = options.entityShadows;
		fancyGraphics = options.fancyGraphics;
	}

	/*
	 * Apply or revert the graphics options for the specified graphics state.
	 */
	public static void applyOptions(GameOptions options, GraphicsState state) {
		if (state == GraphicsState.DEFAULT) {
			options.cloudRenderMode = cloudRenderMode;
			options.ambientOcclusion = ambientOcclusion;
			options.particles = particles;
			options.entityShadows = entityShadows;
			options.fancyGraphics = fancyGraphics;
		} else { // state == GraphicsState.REDUCED
			options.cloudRenderMode = 0;
			options.particles = 2;
			options.entityShadows = false;

			if (state == GraphicsState.MINIMAL) {
				options.ambientOcclusion = 0;
				options.fancyGraphics = false;
			}
		}
	}
}
