/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.wellspring.init;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;

import net.mcreator.wellspring.block.*;
import net.mcreator.wellspring.WellspringMod;

import net.fabricmc.fabric.api.item.v1.BlockTransformerHelper;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;

import java.util.function.Function;

public class WellspringModBlocks {
	public static Block ICHOR;
	public static Block ZDROWYSCULK;
	public static Block CLEARSCULK;
	public static Block CZERWONYSCULK;
	public static Block THESIFT_PORTAL;
	public static Block CHISELEDRAMA;
	public static Block SIFTGRASS;
	public static Block SIFTSCULK;
	public static Block DRZEWO_SIFTOWE_LOG;
	public static Block DRZEWO_SIFTOWE_WOOD;
	public static Block STRIPPED_DRZEWO_SIFTOWE_LOG;
	public static Block STRIPPED_DRZEWO_SIFTOWE_WOOD;
	public static Block DRZEWO_SIFTOWE_PLANKS;
	public static Block DRZEWO_SIFTOWE_LEAVES;
	public static Block DRZEWO_SIFTOWE_STAIRS;
	public static Block DRZEWO_SIFTOWE_SLAB;
	public static Block DRZEWO_SIFTOWE_FENCE;
	public static Block DRZEWO_SIFTOWE_FENCE_GATE;
	public static Block DRZEWO_SIFTOWE_DOOR;
	public static Block DRZEWO_SIFTOWE_TRAPDOOR;
	public static Block DRZEWO_SIFTOWE_PRESSURE_PLATE;
	public static Block DRZEWO_SIFTOWE_BUTTON;
	public static Block DRZEWO_SIFTOWE_SIGN;
	public static Block DRZEWO_SIFTOWE_WALL_SIGN;
	public static Block DRZEWO_SIFTOWE_HANGING_SIGN;
	public static Block DRZEWO_SIFTOWE_WALL_HANGING_SIGN;
	public static Block SIFTWOODVINE;
	public static Block SIFTELLS;
	public static Block ENDCITYVAULT;
	public static Block NOTEBLOCKFIOLETOWY;
	public static Block NOTEBLOCKCZERWONY;
	public static Block NOTEBLOCKZOLTY;
	public static Block NOTEBLOCKZIELONY;
	public static Block NOTEBLOCKNIEBIESKI;
	public static Block PINKSIFTGRASSBLOCK;
	public static Block PINKSIFTDEFAULTBLOCK;
	public static Block BASTION_VAULT;
	public static Block ROSEATEGRASS;
	public static Block ANCIENT_VAULT;
	public static Block JUNGLE_VAULT;
	public static Block FORTRESSVAULT;
	public static Block BLOCKOFSOULS;
	public static Block POLISHEDCLEARSCULK;
	public static Block ORANGE_GRASS_SIFT;

	public static void load() {
		ICHOR = register("ichor", IchorBlock::new);
		ZDROWYSCULK = register("zdrowysculk", ZdrowysculkBlock::new);
		CLEARSCULK = register("clearsculk", ClearsculkBlock::new);
		CZERWONYSCULK = register("czerwonysculk", CzerwonysculkBlock::new);
		THESIFT_PORTAL = register("thesift_portal", ThesiftPortalBlock::new);
		CHISELEDRAMA = register("chiseledrama", ChiseledramaBlock::new);
		SIFTGRASS = register("siftgrass", SiftgrassBlock::new);
		SIFTSCULK = register("siftsculk", SiftsculkBlock::new);
		DRZEWO_SIFTOWE_LOG = register("drzewo_siftowe_log", DrzewoSiftoweLogBlock::new);
		DRZEWO_SIFTOWE_WOOD = register("drzewo_siftowe_wood", DrzewoSiftoweWoodBlock::new);
		STRIPPED_DRZEWO_SIFTOWE_LOG = register("stripped_drzewo_siftowe_log", StrippedDrzewoSiftoweLogBlock::new);
		STRIPPED_DRZEWO_SIFTOWE_WOOD = register("stripped_drzewo_siftowe_wood", StrippedDrzewoSiftoweWoodBlock::new);
		DRZEWO_SIFTOWE_PLANKS = register("drzewo_siftowe_planks", DrzewoSiftowePlanksBlock::new);
		DRZEWO_SIFTOWE_LEAVES = register("drzewo_siftowe_leaves", DrzewoSiftoweLeavesBlock::new);
		DRZEWO_SIFTOWE_STAIRS = register("drzewo_siftowe_stairs", DrzewoSiftoweStairsBlock::new);
		DRZEWO_SIFTOWE_SLAB = register("drzewo_siftowe_slab", DrzewoSiftoweSlabBlock::new);
		DRZEWO_SIFTOWE_FENCE = register("drzewo_siftowe_fence", DrzewoSiftoweFenceBlock::new);
		DRZEWO_SIFTOWE_FENCE_GATE = register("drzewo_siftowe_fence_gate", DrzewoSiftoweFenceGateBlock::new);
		DRZEWO_SIFTOWE_DOOR = register("drzewo_siftowe_door", DrzewoSiftoweDoorBlock::new);
		DRZEWO_SIFTOWE_TRAPDOOR = register("drzewo_siftowe_trapdoor", DrzewoSiftoweTrapdoorBlock::new);
		DRZEWO_SIFTOWE_PRESSURE_PLATE = register("drzewo_siftowe_pressure_plate", DrzewoSiftowePressurePlateBlock::new);
		DRZEWO_SIFTOWE_BUTTON = register("drzewo_siftowe_button", DrzewoSiftoweButtonBlock::new);
		DRZEWO_SIFTOWE_SIGN = register("drzewo_siftowe_sign", DrzewoSiftoweSignBlock::new);
		DRZEWO_SIFTOWE_WALL_SIGN = register("drzewo_siftowe_wall_sign", DrzewoSiftoweWallSignBlock::new);
		DRZEWO_SIFTOWE_HANGING_SIGN = register("drzewo_siftowe_hanging_sign", DrzewoSiftoweHangingSignBlock::new);
		DRZEWO_SIFTOWE_WALL_HANGING_SIGN = register("drzewo_siftowe_wall_hanging_sign", DrzewoSiftoweWallHangingSignBlock::new);
		SIFTWOODVINE = register("siftwoodvine", SiftwoodvineBlock::new);
		SIFTELLS = register("siftells", SiftellsBlock::new);
		ENDCITYVAULT = register("endcityvault", EndcityvaultBlock::new);
		NOTEBLOCKFIOLETOWY = register("noteblockfioletowy", NoteblockfioletowyBlock::new);
		NOTEBLOCKCZERWONY = register("noteblockczerwony", NoteblockczerwonyBlock::new);
		NOTEBLOCKZOLTY = register("noteblockzolty", NoteblockzoltyBlock::new);
		NOTEBLOCKZIELONY = register("noteblockzielony", NoteblockzielonyBlock::new);
		NOTEBLOCKNIEBIESKI = register("noteblockniebieski", NoteblockniebieskiBlock::new);
		PINKSIFTGRASSBLOCK = register("pinksiftgrassblock", PinksiftgrassblockBlock::new);
		PINKSIFTDEFAULTBLOCK = register("pinksiftdefaultblock", PinksiftdefaultblockBlock::new);
		BASTION_VAULT = register("bastion_vault", BastionVaultBlock::new);
		ROSEATEGRASS = register("roseategrass", RoseategrassBlock::new);
		ANCIENT_VAULT = register("ancient_vault", AncientVaultBlock::new);
		JUNGLE_VAULT = register("jungle_vault", JungleVaultBlock::new);
		FORTRESSVAULT = register("fortressvault", FortressvaultBlock::new);
		BLOCKOFSOULS = register("blockofsouls", BlockofsoulsBlock::new);
		POLISHEDCLEARSCULK = register("polishedclearsculk", PolishedclearsculkBlock::new);
		ORANGE_GRASS_SIFT = register("orange_grass_sift", OrangeGrassSiftBlock::new);
		ICHOR_CAULDRON = register("ichor_cauldron", props -> new IchorCauldronBlock());
		ICHOR_SOAKED_SOUL_SAND = register("ichor_soaked_soul_sand", props -> new IchorSoakedSoulSandBlock());
		var fire = FlammableBlockRegistry.getDefaultInstance();
		// (block, igniteOdds = NeoForge getFlammability, burnOdds = NeoForge getFireSpreadSpeed)
		fire.add(DRZEWO_SIFTOWE_LOG, 5, 5);
		fire.add(DRZEWO_SIFTOWE_WOOD, 5, 5);
		fire.add(STRIPPED_DRZEWO_SIFTOWE_LOG, 5, 5);
		fire.add(STRIPPED_DRZEWO_SIFTOWE_WOOD, 5, 5);
		fire.add(DRZEWO_SIFTOWE_PLANKS, 20, 5);
		fire.add(DRZEWO_SIFTOWE_STAIRS, 20, 5);
		fire.add(DRZEWO_SIFTOWE_SLAB, 20, 5);
		fire.add(DRZEWO_SIFTOWE_FENCE, 20, 5);
		fire.add(DRZEWO_SIFTOWE_FENCE_GATE, 20, 5);
		fire.add(DRZEWO_SIFTOWE_LEAVES, 60, 30);
		fire.add(SIFTGRASS, 100, 60);
		fire.add(SIFTWOODVINE, 3, 2);
		fire.add(ICHOR, 1, 2);
		BlockTransformerHelper.registerStripping(WellspringModBlocks.DRZEWO_SIFTOWE_LOG, WellspringModBlocks.STRIPPED_DRZEWO_SIFTOWE_LOG);
		BlockTransformerHelper.registerStripping(WellspringModBlocks.DRZEWO_SIFTOWE_WOOD, WellspringModBlocks.STRIPPED_DRZEWO_SIFTOWE_WOOD);
	}

	// Start of user code block custom blocks
	public static Block ICHOR_CAULDRON;
	public static Block ICHOR_SOAKED_SOUL_SAND;
	// End of user code block custom blocks
	private static <B extends Block> B register(String name, Function<BlockBehaviour.Properties, B> supplier) {
		return (B) Blocks.register(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(WellspringMod.MODID, name)), (Function<BlockBehaviour.Properties, Block>) supplier, BlockBehaviour.Properties.of());
	}

	public static void clientLoad() {
		OrangeGrassSiftBlock.blockColorLoad();
	}
}
