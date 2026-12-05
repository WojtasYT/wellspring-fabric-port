/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.wellspring.init;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;

import net.mcreator.wellspring.block.entity.JungleVaultBlockEntity;
import net.mcreator.wellspring.block.entity.FortressvaultBlockEntity;
import net.mcreator.wellspring.block.entity.EndcityvaultBlockEntity;
import net.mcreator.wellspring.block.entity.BastionVaultBlockEntity;
import net.mcreator.wellspring.block.entity.AncientVaultBlockEntity;
import net.mcreator.wellspring.WellspringMod;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;

public class WellspringModBlockEntities {
	public static BlockEntityType<EndcityvaultBlockEntity> ENDCITYVAULT;
	public static BlockEntityType<BastionVaultBlockEntity> BASTION_VAULT;
	public static BlockEntityType<AncientVaultBlockEntity> ANCIENT_VAULT;
	public static BlockEntityType<JungleVaultBlockEntity> JUNGLE_VAULT;
	public static BlockEntityType<FortressvaultBlockEntity> FORTRESSVAULT;

	public static void load() {
		ENDCITYVAULT = register("endcityvault", WellspringModBlocks.ENDCITYVAULT, EndcityvaultBlockEntity::new);
		BASTION_VAULT = register("bastion_vault", WellspringModBlocks.BASTION_VAULT, BastionVaultBlockEntity::new);
		ANCIENT_VAULT = register("ancient_vault", WellspringModBlocks.ANCIENT_VAULT, AncientVaultBlockEntity::new);
		JUNGLE_VAULT = register("jungle_vault", WellspringModBlocks.JUNGLE_VAULT, JungleVaultBlockEntity::new);
		FORTRESSVAULT = register("fortressvault", WellspringModBlocks.FORTRESSVAULT, FortressvaultBlockEntity::new);
	}

	// Start of user code block custom block entities
	// End of user code block custom block entities
	private static <T extends BlockEntity> BlockEntityType<T> register(String registryname, Block block, FabricBlockEntityTypeBuilder.Factory<? extends T> supplier) {
		return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath(WellspringMod.MODID, registryname), FabricBlockEntityTypeBuilder.<T>create(supplier, block).build());
	}
}