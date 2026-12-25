package net.lostluma.dynamic_fps.impl.fabric

/**
 * An analog for device power states, applied to the Minecraft window.
 *
 * Power states are prioritized based on their order here, see [DynamicFPSMod] for implementation details.
 */
enum class PowerState(val configurabilityLevel: ConfigurabilityLevel) {
    /**
     * Window is currently focused.
     */
    FOCUSED(ConfigurabilityLevel.NONE),

    /**
     * Mouse positioned over unfocused window.
     */
    HOVERED(ConfigurabilityLevel.FULL),

    /**
     * Another application is focused.
     */
    UNFOCUSED(ConfigurabilityLevel.FULL),

    /**
     * Window minimized or otherwise hidden.
     */
    INVISIBLE(ConfigurabilityLevel.FULL),

    /**
     * The device is currently on battery.
     */
    UNPLUGGED(ConfigurabilityLevel.SOME),

    /**
     * User hasn't sent input for some time.
     */
    ABANDONED(ConfigurabilityLevel.FULL),
    ;

    enum class ConfigurabilityLevel {
        NONE,
        SOME,
        FULL,
    }
}
