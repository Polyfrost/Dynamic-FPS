package net.lostluma.dynamic_fps.impl.fabric.util;

import net.lostluma.dynamic_fps.impl.fabric.Constants;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public final class Components {
	/** e.g. keyString("title", "config") -> "title.dynamic_fps.config") */
	public static String translationKey(String domain, String path) {
		return domain + "." + Constants.MOD_ID + "." + path;
	}

	public static Text literal(String value) {
		return new LiteralText(value);
	}

	public static Text translatable(String path, Object... args) {
		return new TranslatableText(path, args);
	}

	public static Text translatable(String domain, String path, Object... args) {
		return new TranslatableText(translationKey(domain, path), args);
	}
}
