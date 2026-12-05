package net.mcreator.wellspring.portal;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.mcreator.wellspring.WellspringMod;
import net.mcreator.wellspring.init.WellspringModBlocks;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ThesiftPortalBlockEntities {
public static BlockEntityType<ThesiftPortalBlockEntity> THESIFT_PORTAL;

public static void load() {
THESIFT_PORTAL = Registry.register(
BuiltInRegistries.BLOCK_ENTITY_TYPE,
Identifier.fromNamespaceAndPath(WellspringMod.MODID, "thesift_portal"),
FabricBlockEntityTypeBuilder.create(ThesiftPortalBlockEntity::new, WellspringModBlocks.THESIFT_PORTAL).build()
);
}
}
