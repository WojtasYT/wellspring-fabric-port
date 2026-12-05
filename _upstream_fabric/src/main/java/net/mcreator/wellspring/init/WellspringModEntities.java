package net.mcreator.wellspring.init;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.mcreator.wellspring.WellspringMod;
import net.mcreator.wellspring.entity.BluubEntity;
import net.mcreator.wellspring.entity.DrzewoSiftoweBoatEntity;
import net.mcreator.wellspring.entity.DrzewoSiftoweChestBoatEntity;
import net.mcreator.wellspring.entity.SeedlingEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class WellspringModEntities {
public static EntityType<BluubEntity> BLUUB;
public static EntityType<SeedlingEntity> SEEDLING;
public static EntityType<DrzewoSiftoweBoatEntity> DRZEWO_SIFTOWE_BOAT;
public static EntityType<DrzewoSiftoweChestBoatEntity> DRZEWO_SIFTOWE_CHEST_BOAT;

public static void load() {
BLUUB = register("bluub", EntityType.Builder.<BluubEntity>of(BluubEntity::new, MobCategory.CREATURE)
.clientTrackingRange(64)
.updateInterval(3)
.sized(1.1f, 0.9f));

SEEDLING = register("seedling", EntityType.Builder.<SeedlingEntity>of(SeedlingEntity::new, MobCategory.CREATURE)
.clientTrackingRange(64)
.updateInterval(3)
.sized(0.7f, 0.6f));

DRZEWO_SIFTOWE_BOAT = register("drzewo_siftowe_boat", EntityType.Builder.<DrzewoSiftoweBoatEntity>of(DrzewoSiftoweBoatEntity::new, MobCategory.MISC)
.clientTrackingRange(10)
.updateInterval(3)
.sized(1.375f, 0.5625f));

DRZEWO_SIFTOWE_CHEST_BOAT = register("drzewo_siftowe_chest_boat", EntityType.Builder.<DrzewoSiftoweChestBoatEntity>of(DrzewoSiftoweChestBoatEntity::new, MobCategory.MISC)
.clientTrackingRange(10)
.updateInterval(3)
.sized(1.375f, 0.5625f));

FabricDefaultAttributeRegistry.register(BLUUB, BluubEntity.createAttributes());
FabricDefaultAttributeRegistry.register(SEEDLING, SeedlingEntity.createAttributes());
}

private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
Identifier id = Identifier.fromNamespaceAndPath(WellspringMod.MODID, name);
ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id);
return Registry.register(BuiltInRegistries.ENTITY_TYPE, id, builder.build(key));
}
}
