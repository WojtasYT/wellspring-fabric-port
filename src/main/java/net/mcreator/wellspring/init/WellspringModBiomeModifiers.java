package net.mcreator.wellspring.init;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import net.mcreator.wellspring.WellspringMod;

import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;

/**
 * Fabric equivalent of the former data/wellspring/neoforge/biome_modifier/*.json files.
 * Applies identical feature additions/removals, carver removals and mob spawns to The Sift biomes.
 */
public final class WellspringModBiomeModifiers {
	private static final ResourceKey<Biome> BIOMTORCH = biome("biomtorch");
	private static final ResourceKey<Biome> PITCHER = biome("pitcher");
	private static final ResourceKey<Biome> ROSEATEBARRENS = biome("roseatebarrens");

	private static final Predicate<BiomeSelectionContext> ALL_SIFT = BiomeSelectors.includeByKey(BIOMTORCH, PITCHER, ROSEATEBARRENS);
	private static final Predicate<BiomeSelectionContext> BIOMTORCH_PITCHER = BiomeSelectors.includeByKey(BIOMTORCH, PITCHER);

	private WellspringModBiomeModifiers() {
	}

	public static void load() {
		// --- Mob spawns (from add_bluub_spawns, bluub_biome_modifier, seedling_biome_modifier) ---
		Predicate<BiomeSelectionContext> roseate = BiomeSelectors.includeByKey(ROSEATEBARRENS);
		BiomeModifications.addSpawn(roseate, MobCategory.MONSTER, WellspringModEntities.BLUUB, 12, 2, 4);
		BiomeModifications.addSpawn(roseate, MobCategory.MONSTER, WellspringModEntities.BLUUB, 9, 1, 2);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(PITCHER), MobCategory.MONSTER, WellspringModEntities.SEEDLING, 10, 1, 2);

		// --- Removals first (additions run in ADDITIONS phase after removals) ---
		BiomeModifications.create(id("sift_removals")).add(ModificationPhase.REMOVALS, ALL_SIFT, ctx -> {
			var gen = ctx.getGenerationSettings();
			gen.removeCarver(carver("minecraft:cave"));
			gen.removeCarver(carver("minecraft:cave_extra_underground"));
			gen.removeCarver(carver("minecraft:canyon"));

			gen.removeFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, feature("minecraft:freeze_top_layer"));
			gen.removeFeature(GenerationStep.Decoration.LAKES, feature("minecraft:lake_lava_underground"));
			gen.removeFeature(GenerationStep.Decoration.LAKES, feature("wellspring:sift_ichor_lake"));

			for (String ore : List.of("ore_coal_upper", "ore_coal_lower", "ore_iron_upper", "ore_iron_middle", "ore_iron_small",
					"ore_gold", "ore_gold_lower", "ore_redstone", "ore_redstone_lower", "ore_diamond", "ore_diamond_medium",
					"ore_diamond_large", "ore_diamond_buried", "ore_lapis", "ore_lapis_buried", "ore_copper", "underwater_magma")) {
				gen.removeFeature(GenerationStep.Decoration.UNDERGROUND_ORES, feature("minecraft:" + ore));
			}
			for (String tree : List.of("trees_plains", "trees_birch", "trees_taiga", "trees_savanna", "trees_swamp", "trees_jungle")) {
				gen.removeFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature("minecraft:" + tree));
			}
		});

		BiomeModifications.create(id("sift_pitcher_tree_removal")).add(ModificationPhase.REMOVALS, BiomeSelectors.includeByKey(PITCHER), ctx ->
				ctx.getGenerationSettings().removeFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature("wellspring:pitcher_tree")));

		// --- Additions ---
		BiomeModifications.create(id("sift_common_additions")).add(ModificationPhase.ADDITIONS, ALL_SIFT, ctx -> {
			var gen = ctx.getGenerationSettings();
			// add_sift_ichor_lake + remove_sift_ichor_lake cancel out on NeoForge (lake removed); keep parity: no sift_ichor_lake
			gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, feature("wellspring:chiseledrama_vein"));
		});

		for (var entry : List.of(
				new BiomeFeatures(BIOMTORCH, "biomtorch"),
				new BiomeFeatures(PITCHER, "pitcher"),
				new BiomeFeatures(ROSEATEBARRENS, "roseatebarrens"))) {
			Predicate<BiomeSelectionContext> sel = BiomeSelectors.includeByKey(entry.biome());
			BiomeModifications.create(id("sift_ichor_" + entry.name())).add(ModificationPhase.ADDITIONS, sel, ctx -> {
				var gen = ctx.getGenerationSettings();
				gen.addFeature(GenerationStep.Decoration.LAKES, feature("wellspring:sift_ichor_pool_surface_" + entry.name()));
				gen.addFeature(GenerationStep.Decoration.LAKES, feature("wellspring:sift_ichor_pool_cave_" + entry.name()));
				gen.addFeature(GenerationStep.Decoration.FLUID_SPRINGS, feature("wellspring:sift_ichor_spring_" + entry.name()));
			});
		}

		BiomeModifications.create(id("sift_biomtorch_pitcher_vegetation")).add(ModificationPhase.ADDITIONS, BIOMTORCH_PITCHER, ctx -> {
			var gen = ctx.getGenerationSettings();
			gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature("wellspring:healthy_sculk_surface"));
			gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature("wellspring:healthy_sculk_cave"));
			gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature("wellspring:sift_hanging_chain"));
			gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature("wellspring:orange_grass_clearsculk_patch"));
			gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature("wellspring:orange_grass_redsculk_patch"));
			gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature("wellspring:siftgrass_zdrowy_patch"));
			gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature("wellspring:siftgrass_redsculk_patch"));
		});

		BiomeModifications.create(id("sift_roseate_vegetation")).add(ModificationPhase.ADDITIONS, roseate, ctx -> {
			var gen = ctx.getGenerationSettings();
			gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature("wellspring:healthy_sculk_cave"));
			gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature("wellspring:sift_cave_grass"));
			gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature("wellspring:sift_hanging_chain"));
			gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature("wellspring:roseate_grass_patch"));
			gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature("wellspring:roseate_tree"));
		});
	}

	private record BiomeFeatures(ResourceKey<Biome> biome, String name) {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(WellspringMod.MODID, path);
	}

	private static ResourceKey<Biome> biome(String name) {
		return ResourceKey.create(Registries.BIOME, id(name));
	}

	private static ResourceKey<PlacedFeature> feature(String namespaced) {
		return ResourceKey.create(Registries.PLACED_FEATURE, Identifier.parse(namespaced));
	}

	private static ResourceKey<WorldCarver> carver(String namespaced) {
		return ResourceKey.create(Registries.CARVER, Identifier.parse(namespaced));
	}
}
