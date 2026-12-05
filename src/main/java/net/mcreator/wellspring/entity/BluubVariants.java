package net.mcreator.wellspring.entity;

import net.mcreator.wellspring.WellspringMod;
import net.minecraft.resources.Identifier;

public final class BluubVariants {
	public static final int DEFAULT = 0;
	public static final int ICHOR = 1;

	public static final Identifier MODEL = Identifier.fromNamespaceAndPath(WellspringMod.MODID, "geo/entity/bluub.geo.json");
	public static final Identifier ANIMATION = Identifier.fromNamespaceAndPath(WellspringMod.MODID, "animations/entity/bluub.animation.json");
	public static final Identifier TEXTURE_DEFAULT = Identifier.fromNamespaceAndPath(WellspringMod.MODID, "textures/entity/bluub.png");
	public static final Identifier TEXTURE_ICHOR = Identifier.fromNamespaceAndPath(WellspringMod.MODID, "textures/entity/ichor_bluub.png");

	private BluubVariants() {
	}

	public static Identifier textureFor(int variant) {
		return variant == ICHOR ? TEXTURE_ICHOR : TEXTURE_DEFAULT;
	}
}