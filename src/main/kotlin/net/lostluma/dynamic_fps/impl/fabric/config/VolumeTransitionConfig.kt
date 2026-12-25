package net.lostluma.dynamic_fps.impl.fabric.config

class VolumeTransitionConfig private constructor(
    private var up: Float,
    private var down: Float,
) {
    var upSpeed: Float
        get() = if (up == -1.0f) IMMEDIATE else up
        set(value) {
            up = if (value >= IMMEDIATE) -1.0f else value
        }

    var downSpeed: Float
        get() = if (down == -1.0f) IMMEDIATE else down
        set(value) {
            down = if (value >= IMMEDIATE) -1.0f else value
        }

    val isActive: Boolean
        get() = up != -1.0f || down != -1.0f

    private companion object {
        const val IMMEDIATE = 10.0f
    }
}
