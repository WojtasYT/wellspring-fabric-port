/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.wellspring.init;

import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;

import net.mcreator.wellspring.entity.DrzewoSiftoweChestBoatEntity;
import net.mcreator.wellspring.entity.DrzewoSiftoweBoatEntity;
import net.mcreator.wellspring.WellspringMod;

public class WellspringModEntities {
	public static EntityType<DrzewoSiftoweBoatEntity> DRZEWO_SIFTOWE_BOAT = register("drzewo_siftowe_boat",
			EntityType.Builder.<DrzewoSiftoweBoatEntity>of(DrzewoSiftoweBoatEntity::new, MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10));
	public static EntityType<DrzewoSiftoweChestBoatEntity> DRZEWO_SIFTOWE_CHEST_BOAT = register("drzewo_siftowe_chest_boat",
			EntityType.Builder.<DrzewoSiftoweChestBoatEntity>of(DrzewoSiftoweChestBoatEntity::new, MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10));

	public static void load() {
	}

	// Start of user code block custom entities
	// End of user code block custom entities
	private static <T extends Entity> EntityType<T> register(String registryname, EntityType.Builder<T> entityTypeBuilder) {
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(WellspringMod.MODID, registryname),
				(EntityType<T>) entityTypeBuilder.build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(WellspringMod.MODID, registryname))));
	}
}