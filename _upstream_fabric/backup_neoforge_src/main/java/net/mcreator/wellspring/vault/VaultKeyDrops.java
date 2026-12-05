package net.mcreator.wellspring.vault;

import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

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
@EventBusSubscriber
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

	@SubscribeEvent
	public static void onServerStopping(ServerStoppingEvent event) {
		TASKS.clear();
	}

	@SubscribeEvent
	public static void onServerTick(ServerTickEvent.Post event) {
		if (TASKS.isEmpty())
			return;
		long now = event.getServer().getTickCount();
		List<Task> due = new ArrayList<>();
		for (Task t : TASKS)
			if (t.tick() <= now)
				due.add(t);
		TASKS.removeAll(due);
		for (Task t : due)
			t.run().run();
	}

	@SubscribeEvent
	public static void onLivingDrops(LivingDropsEvent event) {
		LivingEntity victim = event.getEntity();
		if (!(victim.level() instanceof ServerLevel level) || !(event.getSource().getEntity() instanceof Player))
			return;
		Item key = null;
		float chance = 0f;
		if (victim.getType() == EntityType.PIGLIN_BRUTE) {
			key = VaultIds.key("bastion");
			chance = BRUTE_CHANCE;
		} else if (victim.getType() == EntityType.WARDEN) {
			key = VaultIds.key("ancient");
			chance = WARDEN_CHANCE;
		}
		if (key == null || level.getRandom().nextFloat() >= chance)
			return;
		event.getDrops().add(new ItemEntity(level, victim.getX(), victim.getY() + 0.5, victim.getZ(), new ItemStack(key)));
	}

	@SubscribeEvent
	public static void onLivingDeath(LivingDeathEvent event) {
		if (!(event.getEntity() instanceof EnderDragon dragon) || !(dragon.level() instanceof ServerLevel level) || level.dimension() != Level.END)
			return;
		final long runAt = level.getServer().getTickCount() + DRAGON_KEY_DELAY_TICKS;
		TASKS.add(new Task(runAt, () -> {
			BlockPos origin = new BlockPos(0, 0, 0);
			if (!level.hasChunkAt(origin))
				return;
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, 0, 0);
			level.addFreshEntity(new ItemEntity(level, 0.5, y + 0.5, 0.5, new ItemStack(WellspringModItems.ENDCITYVAULTKEY.get())));
			LOGGER.info("[VaultKeys] klucz endcityvaultkey po pokonaniu smoka na (0, {}, 0)", y);
		}));
	}
}
