package net.mcreator.wellspring.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.mcreator.wellspring.souls.WellspringSouls;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class WellspringClientParticles {
	private static final Map<BlockPos, Long> ACTIVE_SOULS_BLOCKS = new ConcurrentHashMap<>();

	private WellspringClientParticles() {
	}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(WellspringClientParticles::onClientTick);
	}

	public static void markSoulsBlockActive(BlockPos pos) {
		ACTIVE_SOULS_BLOCKS.put(pos.immutable(), System.currentTimeMillis());
	}

	private static void onClientTick(Minecraft mc) {
		if (mc.isPaused()) return;
		ClientLevel level = mc.level;
		if (level == null || ACTIVE_SOULS_BLOCKS.isEmpty()) return;

		long now = System.currentTimeMillis();
		RandomSource random = level.getRandom();
		var it = ACTIVE_SOULS_BLOCKS.entrySet().iterator();

		while (it.hasNext()) {
			Map.Entry<BlockPos, Long> entry = it.next();
			if (now - entry.getValue() > 1500L) {
				it.remove();
				continue;
			}
			BlockPos pos = entry.getKey();
			if (!level.isLoaded(pos)) continue;

			if (random.nextFloat() < 0.35f) {
				double angle = random.nextDouble() * Math.PI * 2.0;
				double r = 0.65 + random.nextDouble() * 0.25;
				double x = pos.getX() + 0.5 + Math.cos(angle) * r;
				double z = pos.getZ() + 0.5 + Math.sin(angle) * r;
				double y = pos.getY() + 0.2 + random.nextDouble() * 0.9;
				level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 0.0, 0.015, 0.0);
			}
		}
	}
}