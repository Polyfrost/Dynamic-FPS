package net.lostluma.dynamic_fps.impl.fabric.config

import com.google.gson.JsonObject
import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import java.io.IOException
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import net.lostluma.dynamic_fps.impl.fabric.Constants
import net.lostluma.dynamic_fps.impl.fabric.service.Services
import net.lostluma.dynamic_fps.impl.fabric.util.JsonUtil
import net.lostluma.dynamic_fps.impl.fabric.util.Logging

object Serialization {
    private const val CONFIG_FILE = "${Constants.MOD_ID}.json"

    fun save() {
        val config = JsonUtil.toJsonTree(DynamicFPSConfig.INSTANCE).asJsonObject
        val parent = JsonUtil.toJsonTree(DynamicFPSConfig.DEFAULTS).asJsonObject

        removeUnchangedFields(config, parent)

        try {
            write(JsonUtil.toJson(config))
        } catch (e: IOException) {
            // Cloth Config's built-in saving does not support catching exceptions :(
            throw IllegalStateException("Failed to save or modify Dynamic FPS config!", e)
        }
    }

    private fun write(data: String) {
        val temporary = Files.createTempFile(Services.PLATFORM.cacheDir, "config", ".json")

        Files.write(temporary, (data + "\n").toByteArray())
        move(temporary, Services.PLATFORM.configDir.resolve(CONFIG_FILE))
    }

    private fun move(from: Path, to: Path) {
        try {
            Files.move(from, to, StandardCopyOption.ATOMIC_MOVE)
        } catch (_: IOException) {
            Files.move(from, to, StandardCopyOption.REPLACE_EXISTING)
        } catch (_: UnsupportedOperationException) {
            Files.move(from, to, StandardCopyOption.REPLACE_EXISTING)
        }
    }

    /**
     * Recursively delete all fields that are equal to the defaults.
     */
    private fun removeUnchangedFields(config: JsonObject, parent: JsonObject) {
        for ((name, other) in parent.entrySet()) {
            val value = config.get(name) ?: continue

            if (value.isJsonObject && other.isJsonObject) {
                removeUnchangedFields(value.asJsonObject, other.asJsonObject)
            }

            if (value == other || (value.isJsonObject && value.asJsonObject.entrySet().isEmpty())) {
                config.remove(name)
            }
        }
    }

    fun loadPersonalized(): DynamicFPSConfig {
        val file = Services.PLATFORM.configDir.resolve(CONFIG_FILE)

        val data = try {
            String(Files.readAllBytes(file))
        } catch (_: NoSuchFileException) {
            null
        } catch (e: IOException) {
            Logging.LOGGER.warn("Failed to read the Dynamic FPS config! Using defaults.", e)
            return loadDefault()
        }

        val config = data?.let(::parse)

        if (config == null) {
            createEmptyConfig(file, isBroken = data != null)
        }

        val root = JsonUtil.toJsonTree(DynamicFPSConfig.DEFAULTS).asJsonObject

        if (config != null) {
            upgradeConfig(config)
            applyValidFields(config, root, root)
        }

        return JsonUtil.fromJson(root, DynamicFPSConfig::class.java) // Ignores regular constructor!
    }

    private fun createEmptyConfig(file: Path, isBroken: Boolean) {
        try {
            if (isBroken) {
                val backup = file.resolveSibling("${file.fileName}.broken")
                Logging.LOGGER.warn("Dynamic FPS config is broken! Using defaults and moving it to {}.", backup)
                Files.move(file, backup, StandardCopyOption.REPLACE_EXISTING)
            }

            write("{}")
        } catch (e: IOException) {
            Logging.LOGGER.warn("Failed to create an empty Dynamic FPS config.", e)
        }
    }

    /**
     * Returns null if the data isn't a JSON object, such as the null bytes a failed save can leave behind.
     */
    // Minecraft 1.8.9's own Gson 2.2.4 doesn't have the replacement yet
    @Suppress("DEPRECATION")
    private fun parse(data: String): JsonObject? = try {
        JsonParser().parse(data) as? JsonObject
    } catch (_: JsonParseException) {
        null
    }

    fun loadDefault(): DynamicFPSConfig {
        val data = try {
            Serialization::class.java.getResourceAsStream("/assets/dynamic_fps/data/default_config.json")
                ?.use { it.readAllBytes() }
                ?: throw IOException("Stream is null.")
        } catch (e: IOException) {
            throw IllegalStateException("Failed to load Dynamic FPS config.", e)
        }

        return JsonUtil.fromJson(String(data), DynamicFPSConfig::class.java)
    }

    private fun upgradeConfig(config: JsonObject) {
        // v3.3.0
        upgradeVolumeMultiplier(config)

        // v3.5.0
        upgradeIdleConfig(config)
    }

    /**
     * Recursively copy all fields that can be loaded from the config to the target, which is part of the root.
     */
    private fun applyValidFields(config: JsonObject, target: JsonObject, root: JsonObject) {
        for ((name, value) in config.entrySet()) {
            val previous = target.get(name)

            if (value.isJsonObject && previous != null && previous.isJsonObject) {
                applyValidFields(value.asJsonObject, previous.asJsonObject, root)
                continue
            }

            target.add(name, value)

            // Gson would also load an empty array as a map, which has none of the default entries
            if (value.isJsonNull || previous?.isJsonObject == true || !canLoad(root)) {
                Logging.LOGGER.warn("Ignoring invalid value {} for {} in the Dynamic FPS config.", value, name)

                if (previous == null) {
                    target.remove(name)
                } else {
                    target.add(name, previous)
                }
            }
        }
    }

    private fun canLoad(root: JsonObject): Boolean = try {
        JsonUtil.fromJson(root, DynamicFPSConfig::class.java)
        true
    } catch (_: RuntimeException) {
        false
    }

    /**
     * Convert each old power state config.
     *
     * - `{ "volume_multiplier": 0.0, ... }`
     * + `{ "volume_multipliers": { "master": 0.0 }, ... }`
     */
    private fun upgradeVolumeMultiplier(root: JsonObject) {
        val states = root.get("states") ?: return

        if (!states.isJsonObject) {
            return
        }

        for ((_, value) in states.asJsonObject.entrySet()) {
            if (!value.isJsonObject) {
                continue
            }

            val element = value.asJsonObject
            val multiplier = element.get("volume_multiplier") ?: continue

            if (!multiplier.isJsonPrimitive || !multiplier.asJsonPrimitive.isNumber) {
                continue
            }

            val multipliers = JsonObject()
            multipliers.add("master", multiplier)

            element.add("volume_multipliers", multipliers)
        }
    }

    /**
     * Replace the `idle_time` field with the new object.
     */
    private fun upgradeIdleConfig(root: JsonObject) {
        val idleTime = root.get("idle_time") ?: return

        if (!idleTime.isJsonPrimitive || !idleTime.asJsonPrimitive.isNumber) {
            return
        }

        val timeout = idleTime.asInt

        // The setting is unused, so no need to migrate
        // Instead the new default value from the JAR will overwrite it
        if (timeout == 0) {
            return
        }

        val idle = JsonObject()
        idle.addProperty("timeout", timeout)

        root.add("idle", idle)
    }
}
