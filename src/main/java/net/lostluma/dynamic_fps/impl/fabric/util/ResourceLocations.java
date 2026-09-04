package net.lostluma.dynamic_fps.impl.fabric.util;

import net.minecraft.resource.Identifier;

public class ResourceLocations {
	public static Identifier of(String namespace, String path) {
		return new Identifier(namespace, path);
	}
}
