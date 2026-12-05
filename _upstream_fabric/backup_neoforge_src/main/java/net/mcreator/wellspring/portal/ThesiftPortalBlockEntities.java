package net.mcreator.wellspring.portal;

import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;

import net.mcreator.wellspring.init.WellspringModBlocks;

/** Rejestracja typu BlockEntity portalu (bez ruszania generowanych plikow MCreatora). */
@EventBusSubscriber
public class ThesiftPortalBlockEntities {
	public static BlockEntityType<ThesiftPortalBlockEntity> TYPE;

	@SubscribeEvent
	public static void register(RegisterEvent event) {
		event.register(Registries.BLOCK_ENTITY_TYPE, helper -> {
			TYPE = new BlockEntityType<>(ThesiftPortalBlockEntity::new, WellspringModBlocks.THESIFT_PORTAL.get());
			helper.register(Identifier.parse("wellspring:thesift_portal"), TYPE);
		});
	}
}
