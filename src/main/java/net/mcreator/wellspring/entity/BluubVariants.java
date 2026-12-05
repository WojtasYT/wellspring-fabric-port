package net.mcreator.wellspring.entity;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;

import net.minecraft.core.BlockPos;

import net.mcreator.wellspring.fluid.IchorFluid;

/**
 * Wariant ichorowy Bluuba: ten sam byt (BluubEntity), inna tekstura i model.
 * Wariant wybierany JEDNORAZOWO przy pojawieniu sie bluba (nie przy wczytaniu z dysku), gdy w poblizu jest ichor.
 */
public final class BluubVariants {
	public static final String DEFAULT_TEXTURE = "teksturabluba-autorska-nowsza";
	public static final String ICHOR_TEXTURE = "teksturabluba-ichor";
	private static final int RADIUS_H = 12;
	private static final int RADIUS_V = 6;

	private BluubVariants() {
	}

	public static void init() {
		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			if (!(entity instanceof BluubEntity bluub) || bluub.loadedFromDisk) {
				return;
			}
			if (!DEFAULT_TEXTURE.equals(bluub.getTexture())) {
				return;
			}
			BlockPos c = bluub.blockPosition();
			for (int dx = -RADIUS_H; dx <= RADIUS_H; dx++) {
				for (int dz = -RADIUS_H; dz <= RADIUS_H; dz++) {
					for (int dy = -RADIUS_V; dy <= RADIUS_V; dy++) {
						BlockPos p = c.offset(dx, dy, dz);
						if (level.hasChunkAt(p) && level.getFluidState(p).getType() instanceof IchorFluid) {
							bluub.setTexture(ICHOR_TEXTURE);
							return;
						}
					}
				}
			}
		});
	}
}
