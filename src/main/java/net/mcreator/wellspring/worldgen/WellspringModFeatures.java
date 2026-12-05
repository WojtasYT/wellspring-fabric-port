package net.mcreator.wellspring.worldgen;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import net.mcreator.wellspring.WellspringMod;
import net.mcreator.wellspring.world.features.foliageplacers.BiomtorchFoliagePlacer;
import net.mcreator.wellspring.world.features.foliageplacers.RoseateFoliagePlacer;
import net.mcreator.wellspring.world.features.treedecorators.HangingVineDecorator;
import net.mcreator.wellspring.world.features.trunkplacers.BiomtorchTrunkPlacer;
import net.mcreator.wellspring.world.features.trunkplacers.RoseateTrunkPlacer;

/**
 * Registers custom worldgen codecs (features, trunk/foliage placers, tree decorators).
 */
public final class WellspringModFeatures {
	private WellspringModFeatures() {
	}

	public static void load() {
		Registry.register(BuiltInRegistries.BLOCK_STATE_PROVIDER_TYPE, Identifier.fromNamespaceAndPath(WellspringMod.MODID, "weighted_state_provider"), WeightedStateProvider.TYPE);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Identifier.fromNamespaceAndPath(WellspringMod.MODID, "ichor_pool"), IchorPoolFeature.CODEC);

		Registry.register(BuiltInRegistries.TRUNK_PLACER_TYPE, Identifier.fromNamespaceAndPath(WellspringMod.MODID, "biomtorch_trunk_placer"), BiomtorchTrunkPlacer.TRUNK_PLACER_TYPE);
		Registry.register(BuiltInRegistries.TRUNK_PLACER_TYPE, Identifier.fromNamespaceAndPath(WellspringMod.MODID, "roseate_trunk_placer"), RoseateTrunkPlacer.TRUNK_PLACER_TYPE);

		Registry.register(BuiltInRegistries.FOLIAGE_PLACER_TYPE, Identifier.fromNamespaceAndPath(WellspringMod.MODID, "biomtorch_foliage_placer"), BiomtorchFoliagePlacer.FOLIAGE_PLACER_TYPE);
		Registry.register(BuiltInRegistries.FOLIAGE_PLACER_TYPE, Identifier.fromNamespaceAndPath(WellspringMod.MODID, "roseate_foliage_placer"), RoseateFoliagePlacer.FOLIAGE_PLACER_TYPE);

		Registry.register(BuiltInRegistries.TREE_DECORATOR_TYPE, Identifier.fromNamespaceAndPath(WellspringMod.MODID, "hanging_vine_decorator"), HangingVineDecorator.DECORATOR_TYPE);
	}
}
