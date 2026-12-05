package net.mcreator.wellspring.vault;

import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;

import net.mcreator.wellspring.init.WellspringModItems;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.function.Supplier;
import java.util.List;

/**
 * Otwieranie skarbcow (bastion, ancient, jungle, fortress) odpowiednim kluczem - niezalezne od generowanych klas MCreatora
 * (BastionVaultBlock itd. moga byc regenerowane). Skarbiec endcityvault ma wlasna logike w EndcityvaultBlock i nie jest tu obslugiwany.
 * Klucz jest zuzywany (poza trybem kreatywnym), nagroda wypada nad skarbcem.
 * Bloki/klucze sa odnajdywane w rejestrze po slowach kluczowych (VaultIds), wiec nie zalezy to od dokladnych nazw rejestrowych.
 */
@EventBusSubscriber
public class VaultInteractions {
	private static final Logger LOGGER = LogUtils.getLogger();

	private record Vault(String name, Supplier<Item> reward) {
	}

	// name = rodzaj szukany w rejestrze przez VaultIds (bastion/ancient/jungle/fortress)
	private static final List<Vault> VAULTS = List.of(
			new Vault("bastion", () -> WellspringModItems.NOTEBLOCKZOLTY.get()),
			new Vault("ancient", () -> WellspringModItems.NOTEBLOCKNIEBIESKI.get()),
			new Vault("jungle", () -> WellspringModItems.NOTEBLOCKZIELONY.get()),
			new Vault("fortress", () -> WellspringModItems.NOTEBLOCKCZERWONY.get()));

	@SubscribeEvent
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		ItemStack stack = event.getItemStack();
		if (stack.isEmpty())
			return;
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		BlockState state = level.getBlockState(pos);
		Block block = state.getBlock();
		Player player = event.getEntity();
		for (Vault v : VAULTS) {
			Block vaultBlock = VaultIds.block(v.name());
			if (vaultBlock == null || vaultBlock != block)
				continue;
			Item keyItem = VaultIds.key(v.name());
			if (keyItem == null) {
				LOGGER.warn("[Vault] brak klucza w rejestrze dla skarbca {}", v.name());
				return;
			}
			if (keyItem != stack.getItem()) {
				if (isAnyKey(stack) && !level.isClientSide()) {
					player.sendSystemMessage(Component.literal("Ten klucz nie pasuje do tego skarbca."));
					event.setCancellationResult(InteractionResult.FAIL);
					event.setCanceled(true);
				}
				return;
			}
			event.setCancellationResult(InteractionResult.SUCCESS);
			event.setCanceled(true);
			if (level.isClientSide())
				return;
			if (!player.isCreative())
				stack.shrink(1);
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, new ItemStack(v.reward().get()));
			level.playSound(null, pos, SoundEvents.VAULT_OPEN_SHUTTER, SoundSource.BLOCKS, 1.0F, 1.0F);
			LOGGER.info("[Vault] {} otwarty przez {} na {}", v.name(), player.getName().getString(), pos.toShortString());
			return;
		}
	}

	private static boolean isAnyKey(ItemStack stack) {
		for (Vault v : VAULTS) {
			Item keyItem = VaultIds.key(v.name());
			if (keyItem != null && keyItem == stack.getItem())
				return true;
		}
		return stack.getItem() == WellspringModItems.ENDCITYVAULTKEY.get();
	}
}
