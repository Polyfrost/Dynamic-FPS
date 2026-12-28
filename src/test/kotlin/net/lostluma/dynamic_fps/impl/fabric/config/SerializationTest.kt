package net.lostluma.dynamic_fps.impl.fabric.config

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.deleteIfExists
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText
import net.lostluma.dynamic_fps.impl.fabric.PowerState
import net.lostluma.dynamic_fps.impl.fabric.service.Services
import net.lostluma.dynamic_fps.impl.fabric.util.JsonUtil
import net.minecraft.sounds.SoundSource
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class SerializationTest {
    init {
        // JUnit's own class loader can't see the game's classes, which breaks the service lookup
        Thread.currentThread().contextClassLoader = javaClass.classLoader
    }

    private val config: Path = Services.PLATFORM.configDir.resolve("dynamic_fps.json")
    private val backup: Path = config.resolveSibling("dynamic_fps.json.broken")

    @BeforeEach
    @AfterEach
    fun cleanUp() {
        config.deleteIfExists()
        backup.deleteIfExists()
    }

    private fun load(json: String): DynamicFPSConfig {
        Files.createDirectories(config.parent)
        config.writeText(json)
        return Serialization.loadPersonalized()
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "\u0000\u0000", "{\"enabled\": fal", "[]", "not json"])
    fun `broken file is backed up and replaced by the defaults`(json: String) {
        val loaded = load(json)

        assertEquals(JsonUtil.toJsonTree(DynamicFPSConfig.DEFAULTS), JsonUtil.toJsonTree(loaded))
        assertEquals(json, backup.readText())
        assertEquals("{}\n", config.readText())
    }

    @Test
    fun `invalid values fall back without resetting the others`() {
        val json = """
            {
              "enabled": false,
              "ignore_initial_click": "sometimes",
              "idle": {"timeout": "soon", "condition": "none"},
              "battery_tracker": null,
              "volume_transition_speed": 3,
              "states": {
                "hovered": {"frame_rate_target": 40, "volume_multipliers": {"music": "loud", "weather": 0.5}},
                "sleeping": {"frame_rate_target": 1}
              }
            }
        """.trimIndent()

        val loaded = load(json)
        val expected = JsonUtil.toJsonTree(DynamicFPSConfig.DEFAULTS).asJsonObject
        expected.addProperty("enabled", false)
        expected.getAsJsonObject("idle").addProperty("condition", "none")
        val hovered = expected.getAsJsonObject("states").getAsJsonObject("hovered")
        hovered.addProperty("frame_rate_target", 40)
        hovered.getAsJsonObject("volume_multipliers").addProperty("weather", 0.5f)

        assertEquals(expected, JsonUtil.toJsonTree(loaded))
        assertEquals(json, config.readText())
        assertFalse(backup.exists())
    }

    @Test
    fun `other types don't replace objects`() {
        val loaded = load("""{"states": []}""")

        assertEquals(JsonUtil.toJsonTree(DynamicFPSConfig.DEFAULTS), JsonUtil.toJsonTree(loaded))
    }

    @Test
    fun `file that can't be read is left alone`() {
        Files.createDirectories(config)

        val loaded = Serialization.loadPersonalized()

        assertEquals(JsonUtil.toJsonTree(DynamicFPSConfig.DEFAULTS), JsonUtil.toJsonTree(loaded))
        assertTrue(Files.isDirectory(config))
        assertFalse(backup.exists())
    }

    @Test
    fun `settings from old versions are converted`() {
        val loaded = load("""{"idle_time": 8, "states": {"unfocused": {"volume_multiplier": 0.5}}}""")

        assertEquals(8, loaded.idle.timeout)
        assertEquals(0.5f, loaded.get(PowerState.UNFOCUSED).volumeMultiplier(SoundSource.MASTER))
        assertTrue(loaded.enabled)
    }

    @Test
    fun `changed volume is saved and keeps the other values`() {
        val instance = DynamicFPSConfig.INSTANCE
        val previous = instance.get(PowerState.UNFOCUSED).volumeMultiplier(SoundSource.MASTER)

        try {
            instance.setVolumeMultiplier(PowerState.UNFOCUSED, SoundSource.MASTER, 1.0f)
            instance.saveVolume()

            assertEquals(0.25f, DynamicFPSConfig.DEFAULTS.get(PowerState.UNFOCUSED).volumeMultiplier(SoundSource.MASTER))
            assertEquals(JsonUtil.toJsonTree(instance), JsonUtil.toJsonTree(Serialization.loadPersonalized()))
            assertEquals(1.0f, Serialization.loadPersonalized().get(PowerState.UNFOCUSED).volumeMultiplier(SoundSource.MASTER))
        } finally {
            instance.setVolumeMultiplier(PowerState.UNFOCUSED, SoundSource.MASTER, previous)
            instance.saveVolume()
        }
    }

    @Test
    fun `saving without a changed volume leaves the file alone`() {
        val instance = DynamicFPSConfig.INSTANCE
        val master = instance.get(PowerState.UNFOCUSED).volumeMultiplier(SoundSource.MASTER)
        val json = """{"enabled": false, "edited": "by hand"}"""
        load(json)

        instance.setVolumeMultiplier(PowerState.UNFOCUSED, SoundSource.MASTER, master)
        instance.saveVolume()

        assertEquals(json, config.readText())
    }
}
