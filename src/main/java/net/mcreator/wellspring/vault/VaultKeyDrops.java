package net.mcreator.wellspring.vault;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.damagesource.DamageSource;

import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

import net.mcreator.wellspring.init.WellspringModItems;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.List;
import java.util.ArrayList;

/**
 * Zrodla kluczy do skarbcow:
 *  - endcityvaultkey: za KAZDYM pokonaniem smoka Endu, wypada tam, gdzie zwykle jest jajo smoka (srodek portalu wyjsciowego)
 *  - bastionvaultkey: brutalny piglin zabity przez gracza, szansa BRUTE_CHANCE
 *  - ancientvaultkey: warden zabity przez gracza, szansa WARDEN_CHANCE
 *  - junglevaultkey / fortressvaultkey: lootem w skrzyniach (patrz PROMPT_DLA_AGENTA_VAULTS.md)
 */
public class VaultKeyDrops {
	private static final Logger LOGGER = LogUtils.getLogger();
	// ---- POKRETLA ----
	private static final float BRUTE_CHANCE = 1.0f / 3.0f;
	private static final float WARDEN_CHANCE = 1.0f;
	/** Opoznienie dropu klucza po smierci smoka: animacja smierci (200 ticków) + tworzenie portalu. */
	private static final int DRAGON_KEY_DELAY_TICKS = 260;

	private record Task(long tick, Runnable run) {
	}

	private static final List<Task> TASKS = new ArrayList<>();

	private static boolean initialized = false;

	public static void init() {
		if (initialized)
			return;
		initialized = true;
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> TASKS.clear());
		ServerTickEvents.END_SERVER_TICK.register(VaultKeyDrops::onServerTick);
		ServerLivingEntityEvents.AFTER_DEATH.register(VaultKeyDrops::onLivingDeath);
	}

	private static void onServerTick(MinecraftServer server) {
		if (TASKS.isEmpty())
			return;
		long now = server.getTickCount();
		List<Task> due = new ArrayList<>();
		for (Task t : TASKS)
			if (t.tick() <= now)
				due.add(t);
		TASKS.removeAll(due);
		for (Task t : due)
			t.run().run();
	}

	private static void onLivingDeath(LivingEntity victim, DamageSource source) {
		if (!(victim.level() instanceof ServerLevel level))
			return;
		if (source.getEntity() instanceof Player) {
			Item key = null;
			float chance = 0f;
			if (victim instanceof net.minecraft.world.entity.monster.piglin.PiglinBrute) {
				key = VaultIds.key("bastion");
				chance = BRUTE_CHANCE;
			} else if (victim instanceof net.minecraft.world.entity.monster.warden.Warden) {
				key = VaultIds.key("ancient");
				chance = WARDEN_CHANCE;
			}
			if (key != null && level.getRandom().nextFloat() < chance) {
				level.addFreshEntity(new ItemEntity(level, victim.getX(), victim.getY() + 0.5, victim.getZ(), new ItemStack(key)));
			}
		}
		if (!(victim instanceof EnderDragon) || level.dimension() != Level.END)
			return;
		final long runAt = level.getServer().getTickCount() + DRAGON_KEY_DELAY_TICKS;
		TASKS.add(new Task(runAt, () -> {
			BlockPos origin = new BlockPos(0, 0, 0);
			if (!level.hasChunkAt(origin))
				return;
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, 0, 0);
			level.addFreshEntity(new ItemEntity(level, 0.5, y + 0.5, 0.5, new ItemStack(WellspringModItems.ENDCITYVAULTKEY)));
			LOGGER.info("[VaultKeys] klucz endcityvaultkey po pokonaniu smoka na (0, {}, 0)", y);
		}));
	}
}
