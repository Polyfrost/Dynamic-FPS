package net.lostluma.dynamic_fps.impl.fabric.util;

import net.lostluma.dynamic_fps.impl.fabric.Constants;
import net.minecraft.text.LiteralText;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

public final class Components {
	/** e.g. keyString("title", "config") -> "title.dynamic_fps.config") */
	public static String translationKey(String domain, String path) {
		return domain + "." + Constants.MOD_ID + "." + path;
	}

	public static Component literal(String value) {
		return new LiteralText(value);
	}

	public static Component translatable(String path, Object... args) {
		return new TranslatableContents(path, args);
	}

	public static Component translatable(String domain, String path, Object... args) {
		return new TranslatableContents(translationKey(domain, path), args);
	}
}
