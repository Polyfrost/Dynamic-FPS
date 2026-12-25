package net.lostluma.dynamic_fps.impl.fabric.util

import com.google.gson.FieldNamingPolicy
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonParseException
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import java.lang.reflect.Type
import java.util.Locale

object JsonUtil {
    private val GSON: Gson = GsonBuilder()
        .setLenient()
        .serializeNulls()
        .setPrettyPrinting()
        .enableComplexMapKeySerialization()
        .registerTypeHierarchyAdapter(Enum::class.java, EnumSerializer)
        .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        .create()

    fun toJson(element: JsonElement): String = GSON.toJson(element)

    fun toJsonTree(value: Any): JsonElement = GSON.toJsonTree(value)

    fun <T> fromJson(data: String, type: Class<T>): T = GSON.fromJson(data, type)

    fun <T> fromJson(data: JsonElement, type: Class<T>): T = GSON.fromJson(data, type)

    private object EnumSerializer : JsonSerializer<Enum<*>>, JsonDeserializer<Enum<*>> {
        override fun serialize(instance: Enum<*>, type: Type, context: JsonSerializationContext): JsonElement =
            JsonPrimitive(instance.name.lowercase(Locale.ROOT))

        override fun deserialize(element: JsonElement, type: Type, context: JsonDeserializationContext): Enum<*> {
            val name = element.asString.uppercase(Locale.ROOT)

            return (type as Class<*>).enumConstants.firstOrNull { (it as Enum<*>).name == name } as Enum<*>?
                ?: throw JsonParseException("No enum constant ${type.typeName}.$name")
        }
    }
}
