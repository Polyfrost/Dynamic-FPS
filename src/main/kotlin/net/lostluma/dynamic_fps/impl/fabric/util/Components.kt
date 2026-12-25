package net.lostluma.dynamic_fps.impl.fabric.util

import net.lostluma.dynamic_fps.impl.fabric.Constants
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.contents.TranslatableContents
import net.minecraft.text.LiteralText

object Components {
    /**
     * For example, `translationKey("title", "config")` returns `title.dynamic_fps.config`.
     */
    fun translationKey(domain: String, path: String): String = "$domain.${Constants.MOD_ID}.$path"

    fun literal(value: String): Component = LiteralText(value)

    fun translatable(domain: String, path: String): Component = TranslatableContents(translationKey(domain, path))

    fun translatable(domain: String, path: String, argument: Any): Component =
        TranslatableContents(translationKey(domain, path), argument)
}
