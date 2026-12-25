package net.lostluma.dynamic_fps.impl.fabric.service

import java.util.ServiceLoader

object Services {
    @JvmField
    val PLATFORM: Platform = load(Platform::class.java)

    @JvmField
    val MOD_COMPAT: ModCompat = load(ModCompat::class.java)

    private fun <T : Any> load(type: Class<T>): T = ServiceLoader.load(type).findFirst()
        .orElseThrow { IllegalStateException("Failed to load Dynamic FPS ${type.simpleName} service!") }
}
