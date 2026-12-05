package net.mcreator.wellspring.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.mcreator.wellspring.init.WellspringModParticleTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class SiftMotes {
	private static final ResourceKey<Level> THESIFT_DIMENSION = ResourceKey.create(
			Registries.DIMENSION, Identifier.parse("wellspring:thesift")
	);

	private static final long PERIOD_TICKS = 12000L;
	private static final long FADE_TICKS = 600L;

	private SiftMotes() {
	}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(SiftMotes::onClientTick);
	}

	private static void onClientTick(Minecraft mc) {
		if (mc.isPaused()) return;
		ClientLevel level = mc.level;
		Player player = mc.player;
		if (level == null || player == null) return;
		if (!level.dimension().equals(THESIFT_DIMENSION)) return;

		float presence = computeStage3Presence(level.getDefaultClockTime());
		if (presence <= 0.001f) return;

		RandomSource random = level.getRandom();
		int attempts = Mth.ceil(16.0f * presence);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		for (int i = 0; i < attempts; i++) {
			if (random.nextFloat() > presence) continue;

			double x = player.getX() + (random.nextDouble() - 0.5) * 44.0;
			double y = player.getY() + (random.nextDouble() - 0.35) * 26.0;
			double z = player.getZ() + (random.nextDouble() - 0.5) * 44.0;

			pos.set(Mth.floor(x), Mth.floor(y), Mth.floor(z));
			if (!level.isLoaded(pos)) continue;

			BlockState state = level.getBlockState(pos);
			if (!state.isAir() || !state.getFluidState().isEmpty()) continue;

			level.addParticle(WellspringModParticleTypes.SIFT_MOTE, x, y, z, 0.0, 0.0, 0.0);
		}
	}

	public static float computeStage3Presence(long dayTime) {
		long cyclePos = Math.floorMod(dayTime, PERIOD_TICKS);
		int stage = (int) Math.floorMod(Math.floorDiv(dayTime, PERIOD_TICKS), 3L);
		long fadeStart = PERIOD_TICKS - FADE_TICKS;

		if (stage == 1) {
			if (cyclePos < fadeStart) return 0.0f;
			return Mth.clamp((float) (cyclePos - fadeStart) / (float) FADE_TICKS, 0.0f, 1.0f);
		} else if (stage == 2) {
			if (cyclePos < fadeStart) return 1.0f;
			float fadeOut = Mth.clamp((float) (cyclePos - fadeStart) / (float) FADE_TICKS, 0.0f, 1.0f);
			return 1.0f - fadeOut;
		}
		return 0.0f;
	}
}