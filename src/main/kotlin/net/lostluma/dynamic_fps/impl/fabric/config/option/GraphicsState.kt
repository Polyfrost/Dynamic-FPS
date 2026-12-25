package net.lostluma.dynamic_fps.impl.fabric.config.option

/**
 * Graphics settings to apply within a given power state.
 */
enum class GraphicsState {
    /**
     * User-defined graphics settings via the options menu.
     */
    DEFAULT,

    /**
     * Reduce graphics settings which do not cause the world to reload.
     */
    REDUCED,

    /**
     * Reduce graphics settings to minimal values, this will reload the world!
     */
    MINIMAL,
}
