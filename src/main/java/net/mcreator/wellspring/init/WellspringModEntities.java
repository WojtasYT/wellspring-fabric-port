package net.mcreator.wellspring.init;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import net.mcreator.wellspring.WellspringMod;
import net.mcreator.wellspring.entity.BluubEntity;
import net.mcreator.wellspring.entity.BluubVariants;
import net.mcreator.wellspring.entity.DrzewoSiftoweBoatEntity;
import net.mcreator.wellspring.entity.DrzewoSiftoweChestBoatEntity;
import net.mcreator.wellspring.entity.SeedlingEntity;

public class WellspringModEntities {
	public static EntityType<DrzewoSiftoweBoatEntity> DRZEWO_SIFTOWE_BOAT;
	public static EntityType<DrzewoSiftoweChestBoatEntity> DRZEWO_SIFTOWE_CHEST_BOAT;
	public static EntityType<BluubEntity> BLUUB;
	public static EntityType<SeedlingEntity> SEEDLING;

	public static void load() {
		DRZEWO_SIFTOWE_BOAT = register("drzewo_siftowe_boat",
				EntityType.Builder.<DrzewoSiftoweBoatEntity>of(DrzewoSiftoweBoatEntity::new, MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10));
		DRZEWO_SIFTOWE_CHEST_BOAT = register("drzewo_siftowe_chest_boat",
				EntityType.Builder.<DrzewoSiftoweChestBoatEntity>of(DrzewoSiftoweChestBoatEntity::new, MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10));
		BLUUB = register("bluub",
				EntityType.Builder.<BluubEntity>of(BluubEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).sized(0.6f, 1.8f));
		SEEDLING = register("seedling",
				EntityType.Builder.<SeedlingEntity>of(SeedlingEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).notInPeaceful().sized(0.6f, 1.8f));

		FabricDefaultAttributeRegistry.register(BLUUB, BluubEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SEEDLING, SeedlingEntity.createAttributes());

		BluubEntity.registerSpawnPlacement();
		SeedlingEntity.registerSpawnPlacement();
		BluubVariants.init();
	}

	private static <T extends Entity> EntityType<T> register(String registryname, EntityType.Builder<T> builder) {
		Identifier id = Identifier.fromNamespaceAndPath(WellspringMod.MODID, registryname);
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id);
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, id, builder.build(key));
	}
}
