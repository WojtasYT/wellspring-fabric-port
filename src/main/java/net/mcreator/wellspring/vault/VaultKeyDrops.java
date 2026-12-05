package net.mcreator.wellspring.vault;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.mcreator.wellspring.init.WellspringModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.item.ItemStack;

public final class VaultKeyDrops {
	private VaultKeyDrops() {
	}

	public static void init() {
		ServerLivingEntityEvents.AFTER_DEATH.register(VaultKeyDrops::onEntityDeath);
	}

	private static void onEntityDeath(LivingEntity entity, DamageSource source) {
		if (!(entity.level() instanceof ServerLevel level)) return;

		ItemStack drop = ItemStack.EMPTY;
		if (entity instanceof EnderDragon) {
			drop = new ItemStack(WellspringModItems.ENDCITYVAULTKEY);
		} else if (entity instanceof Warden) {
			drop = new ItemStack(WellspringModItems.ENDCITYVAULTKEY);
		} else if (entity instanceof PiglinBrute && level.getRandom().nextFloat() < 0.25f) {
			drop = new ItemStack(WellspringModItems.ENDCITYVAULTKEY);
		}

		if (!drop.isEmpty()) {
			level.addFreshEntity(new ItemEntity(level, entity.getX(), entity.getY() + 0.5, entity.getZ(), drop));
		}
	}
}
