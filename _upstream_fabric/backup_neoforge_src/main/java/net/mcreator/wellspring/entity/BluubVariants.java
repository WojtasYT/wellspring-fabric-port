package net.mcreator.wellspring.entity;

import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;

import net.mcreator.wellspring.fluid.IchorFluid;

/**
 * Wariant ichorowy Bluuba: ten sam byt (BluubEntity), inna tekstura i model.
 * Wariant wybierany JEDNORAZOWO przy pojawieniu sie bluba (nie przy wczytaniu z dysku), gdy w poblizu jest ichor.
 * Zapis: istniejace pole TEXTURE (zapisywane w NBT przez BluubEntity), wiec wariant zostaje po zapisie swiata.
 * Klasa jest po stronie wspolnej (bez klas klienckich) - model/render czytaja ICHOR_TEXTURE.
 */
@EventBusSubscriber
public class BluubVariants {
	public static final String DEFAULT_TEXTURE = "teksturabluba-autorska-nowsza";
	public static final String ICHOR_TEXTURE = "teksturabluba-ichor";
	/** Promien poszukiwania ichoru wokol miejsca pojawienia sie (poziomo / pionowo). */
	private static final int RADIUS_H = 12;
	private static final int RADIUS_V = 6;

	@SubscribeEvent
	public static void onJoin(EntityJoinLevelEvent event) {
		if (event.loadedFromDisk() || event.getLevel().isClientSide())
			return;
		if (!(event.getEntity() instanceof BluubEntity bluub))
			return;
		if (!DEFAULT_TEXTURE.equals(bluub.getTexture()))
			return; // wariant juz ustawiony
		Level level = event.getLevel();
		BlockPos c = bluub.blockPosition();
		for (int dx = -RADIUS_H; dx <= RADIUS_H; dx++)
			for (int dz = -RADIUS_H; dz <= RADIUS_H; dz++)
				for (int dy = -RADIUS_V; dy <= RADIUS_V; dy++) {
					BlockPos p = c.offset(dx, dy, dz);
					if (level.hasChunkAt(p) && level.getFluidState(p).getType() instanceof IchorFluid) {
						bluub.setTexture(ICHOR_TEXTURE);
						return;
					}
				}
	}
}
