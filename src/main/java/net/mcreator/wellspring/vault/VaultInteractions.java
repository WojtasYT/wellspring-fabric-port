package net.mcreator.wellspring.vault;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.mcreator.wellspring.init.WellspringModBlocks;
import net.mcreator.wellspring.init.WellspringModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

public final class VaultInteractions {
	private VaultInteractions() {
	}

	public static void init() {
		UseBlockCallback.EVENT.register(VaultInteractions::onUseBlock);
	}

	private static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
		if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.PASS;
		}
		BlockPos pos = hitResult.getBlockPos();
		BlockState state = serverLevel.getBlockState(pos);
		ItemStack held = player.getItemInHand(hand);

		if (state.is(WellspringModBlocks.ENDCITYVAULT) && held.is(WellspringModItems.ENDCITYVAULTKEY)) {
			if (!player.getAbilities().instabuild) {
				held.shrink(1);
			}
			ejectVaultLoot(serverLevel, pos, List.of(
					new ItemStack(Items.NETHERITE_SCRAP, 2),
					new ItemStack(Items.SHULKER_SHELL, 2),
					new ItemStack(Items.ECHO_SHARD, 4),
					new ItemStack(Items.DIAMOND, 6)
			));
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	private static void ejectVaultLoot(ServerLevel level, BlockPos pos, List<ItemStack> lootPool) {
		level.playSound(null, pos, SoundEvents.VAULT_OPEN_SHUTTER, SoundSource.BLOCKS, 1.0f, 1.0f);
		level.playSound(null, pos, SoundEvents.VAULT_EJECT_ITEM, SoundSource.BLOCKS, 1.0f, 1.0f);
		level.sendParticles(ParticleTypes.PORTAL, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 25, 0.3, 0.3, 0.3, 0.1);

		ItemStack reward = lootPool.get(level.getRandom().nextInt(lootPool.size())).copy();
		ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5, reward);
		entity.setDeltaMovement(0.0, 0.28, 0.0);
		level.addFreshEntity(entity);
	}
}
