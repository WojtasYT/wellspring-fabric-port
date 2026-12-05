/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.wellspring.init;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.Direction;

import net.mcreator.wellspring.item.*;
import net.mcreator.wellspring.WellspringMod;

import java.util.function.Function;

public class WellspringModItems {
	public static Item ICHOR_BUCKET;
	public static Item ZDROWYSCULK;
	public static Item CLEARSCULK;
	public static Item CZERWONYSCULK;
	public static Item THESIFT;
	public static Item CHISELEDRAMA;
	public static Item SIFTGRASS;
	public static Item SIFTSCULK;
	public static Item DRZEWO_SIFTOWE_LOG;
	public static Item DRZEWO_SIFTOWE_WOOD;
	public static Item STRIPPED_DRZEWO_SIFTOWE_LOG;
	public static Item STRIPPED_DRZEWO_SIFTOWE_WOOD;
	public static Item DRZEWO_SIFTOWE_PLANKS;
	public static Item DRZEWO_SIFTOWE_LEAVES;
	public static Item DRZEWO_SIFTOWE_STAIRS;
	public static Item DRZEWO_SIFTOWE_SLAB;
	public static Item DRZEWO_SIFTOWE_FENCE;
	public static Item DRZEWO_SIFTOWE_FENCE_GATE;
	public static Item DRZEWO_SIFTOWE_DOOR;
	public static Item DRZEWO_SIFTOWE_TRAPDOOR;
	public static Item DRZEWO_SIFTOWE_PRESSURE_PLATE;
	public static Item DRZEWO_SIFTOWE_BUTTON;
	public static Item DRZEWO_SIFTOWE_SIGN;
	public static Item DRZEWO_SIFTOWE_HANGING_SIGN;
	public static Item DRZEWO_SIFTOWE_BOAT;
	public static Item DRZEWO_SIFTOWE_CHEST_BOAT;
	public static Item SIFTWOODVINE;
	public static Item SIFTELLS;
	public static Item ENDCITYVAULT;
	public static Item NOTEBLOCKFIOLETOWY;
	public static Item NOTEBLOCKCZERWONY;
	public static Item ENDCITYVAULTKEY;
	public static Item NOTEBLOCKZOLTY;
	public static Item NOTEBLOCKZIELONY;
	public static Item NOTEBLOCKNIEBIESKI;
	public static Item PINKSIFTGRASSBLOCK;
	public static Item PINKSIFTDEFAULTBLOCK;
	public static Item BASTION_VAULT;
	public static Item BASTIONVAULTKEY;
	public static Item ROSEATEGRASS;
	public static Item BLUUB_SPAWN_EGG;
	public static Item SEEDLING_SPAWN_EGG;
	public static Item ANCIENT_VAULT;
	public static Item ANCIENTVAULTKEY;
	public static Item JUNGLE_VAULT;
	public static Item JUNGLEVAULTKEY;
	public static Item FORTRESSVAULTKEY;
	public static Item FORTRESSVAULT;
	public static Item BLOCKOFSOULS;
	public static Item POLISHEDCLEARSCULK;
	public static Item ORANGE_GRASS_SIFT;

	public static void load() {
		ICHOR_BUCKET = register("ichor_bucket", IchorItem::new);
		ZDROWYSCULK = block(WellspringModBlocks.ZDROWYSCULK, "zdrowysculk");
		CLEARSCULK = block(WellspringModBlocks.CLEARSCULK, "clearsculk");
		CZERWONYSCULK = block(WellspringModBlocks.CZERWONYSCULK, "czerwonysculk");
		THESIFT = register("thesift", ThesiftItem::new);
		CHISELEDRAMA = block(WellspringModBlocks.CHISELEDRAMA, "chiseledrama");
		SIFTGRASS = block(WellspringModBlocks.SIFTGRASS, "siftgrass");
		SIFTSCULK = block(WellspringModBlocks.SIFTSCULK, "siftsculk");
		DRZEWO_SIFTOWE_LOG = block(WellspringModBlocks.DRZEWO_SIFTOWE_LOG, "drzewo_siftowe_log");
		DRZEWO_SIFTOWE_WOOD = block(WellspringModBlocks.DRZEWO_SIFTOWE_WOOD, "drzewo_siftowe_wood");
		STRIPPED_DRZEWO_SIFTOWE_LOG = block(WellspringModBlocks.STRIPPED_DRZEWO_SIFTOWE_LOG, "stripped_drzewo_siftowe_log");
		STRIPPED_DRZEWO_SIFTOWE_WOOD = block(WellspringModBlocks.STRIPPED_DRZEWO_SIFTOWE_WOOD, "stripped_drzewo_siftowe_wood");
		DRZEWO_SIFTOWE_PLANKS = block(WellspringModBlocks.DRZEWO_SIFTOWE_PLANKS, "drzewo_siftowe_planks");
		DRZEWO_SIFTOWE_LEAVES = block(WellspringModBlocks.DRZEWO_SIFTOWE_LEAVES, "drzewo_siftowe_leaves");
		DRZEWO_SIFTOWE_STAIRS = block(WellspringModBlocks.DRZEWO_SIFTOWE_STAIRS, "drzewo_siftowe_stairs");
		DRZEWO_SIFTOWE_SLAB = block(WellspringModBlocks.DRZEWO_SIFTOWE_SLAB, "drzewo_siftowe_slab");
		DRZEWO_SIFTOWE_FENCE = block(WellspringModBlocks.DRZEWO_SIFTOWE_FENCE, "drzewo_siftowe_fence");
		DRZEWO_SIFTOWE_FENCE_GATE = block(WellspringModBlocks.DRZEWO_SIFTOWE_FENCE_GATE, "drzewo_siftowe_fence_gate");
		DRZEWO_SIFTOWE_DOOR = doubleBlock(WellspringModBlocks.DRZEWO_SIFTOWE_DOOR, "drzewo_siftowe_door");
		DRZEWO_SIFTOWE_TRAPDOOR = block(WellspringModBlocks.DRZEWO_SIFTOWE_TRAPDOOR, "drzewo_siftowe_trapdoor");
		DRZEWO_SIFTOWE_PRESSURE_PLATE = block(WellspringModBlocks.DRZEWO_SIFTOWE_PRESSURE_PLATE, "drzewo_siftowe_pressure_plate");
		DRZEWO_SIFTOWE_BUTTON = block(WellspringModBlocks.DRZEWO_SIFTOWE_BUTTON, "drzewo_siftowe_button");
		DRZEWO_SIFTOWE_SIGN = signBlock(WellspringModBlocks.DRZEWO_SIFTOWE_SIGN, "drzewo_siftowe_sign", WellspringModBlocks.DRZEWO_SIFTOWE_WALL_SIGN, new Item.Properties().stacksTo(16));
		DRZEWO_SIFTOWE_HANGING_SIGN = hangingSignBlock(WellspringModBlocks.DRZEWO_SIFTOWE_HANGING_SIGN, "drzewo_siftowe_hanging_sign", WellspringModBlocks.DRZEWO_SIFTOWE_WALL_HANGING_SIGN, new Item.Properties().stacksTo(16));
		DRZEWO_SIFTOWE_BOAT = register("drzewo_siftowe_boat", properties -> new BoatItem(WellspringModEntities.DRZEWO_SIFTOWE_BOAT, properties.stacksTo(1)));
		DRZEWO_SIFTOWE_CHEST_BOAT = register("drzewo_siftowe_chest_boat", properties -> new BoatItem(WellspringModEntities.DRZEWO_SIFTOWE_CHEST_BOAT, properties.stacksTo(1)));
		SIFTWOODVINE = block(WellspringModBlocks.SIFTWOODVINE, "siftwoodvine");
		SIFTELLS = block(WellspringModBlocks.SIFTELLS, "siftells");
		ENDCITYVAULT = block(WellspringModBlocks.ENDCITYVAULT, "endcityvault");
		NOTEBLOCKFIOLETOWY = block(WellspringModBlocks.NOTEBLOCKFIOLETOWY, "noteblockfioletowy");
		NOTEBLOCKCZERWONY = block(WellspringModBlocks.NOTEBLOCKCZERWONY, "noteblockczerwony");
		ENDCITYVAULTKEY = register("endcityvaultkey", EndcityvaultkeyItem::new);
		NOTEBLOCKZOLTY = block(WellspringModBlocks.NOTEBLOCKZOLTY, "noteblockzolty");
		NOTEBLOCKZIELONY = block(WellspringModBlocks.NOTEBLOCKZIELONY, "noteblockzielony");
		NOTEBLOCKNIEBIESKI = block(WellspringModBlocks.NOTEBLOCKNIEBIESKI, "noteblockniebieski");
		PINKSIFTGRASSBLOCK = block(WellspringModBlocks.PINKSIFTGRASSBLOCK, "pinksiftgrassblock");
		PINKSIFTDEFAULTBLOCK = block(WellspringModBlocks.PINKSIFTDEFAULTBLOCK, "pinksiftdefaultblock");
		BASTION_VAULT = block(WellspringModBlocks.BASTION_VAULT, "bastion_vault");
		BASTIONVAULTKEY = register("bastionvaultkey", BastionvaultkeyItem::new);
		ROSEATEGRASS = block(WellspringModBlocks.ROSEATEGRASS, "roseategrass");
		BLUUB_SPAWN_EGG = register("bluub_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(WellspringModEntities.BLUUB)));
		SEEDLING_SPAWN_EGG = register("seedling_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(WellspringModEntities.SEEDLING)));
		ANCIENT_VAULT = block(WellspringModBlocks.ANCIENT_VAULT, "ancient_vault");
		ANCIENTVAULTKEY = register("ancientvaultkey", AncientvaultkeyItem::new);
		JUNGLE_VAULT = block(WellspringModBlocks.JUNGLE_VAULT, "jungle_vault");
		JUNGLEVAULTKEY = register("junglevaultkey", JunglevaultkeyItem::new);
		FORTRESSVAULTKEY = register("fortressvaultkey", FortressvaultkeyItem::new);
		FORTRESSVAULT = block(WellspringModBlocks.FORTRESSVAULT, "fortressvault");
		BLOCKOFSOULS = block(WellspringModBlocks.BLOCKOFSOULS, "blockofsouls", new Item.Properties().rarity(Rarity.UNCOMMON));
		POLISHEDCLEARSCULK = block(WellspringModBlocks.POLISHEDCLEARSCULK, "polishedclearsculk");
		ORANGE_GRASS_SIFT = block(WellspringModBlocks.ORANGE_GRASS_SIFT, "orange_grass_sift");
	}

	// Start of user code block custom items
	// End of user code block custom items
	private static <I extends Item> I register(String name, Function<Item.Properties, ? extends I> supplier) {
		return (I) registerItem(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(WellspringMod.MODID, name)), (Function<Item.Properties, Item>) supplier, new Item.Properties());
	}

	private static Item block(Block block, String name) {
		return block(block, name, new Item.Properties());
	}

	private static Item block(Block block, String name, Item.Properties properties) {
		return registerItem(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(WellspringMod.MODID, name)), prop -> new BlockItem(block, prop), properties);
	}

	private static Item doubleBlock(Block block, String name) {
		return doubleBlock(block, name, new Item.Properties());
	}

	private static Item doubleBlock(Block block, String name, Item.Properties properties) {
		return registerItem(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(WellspringMod.MODID, name)), prop -> new DoubleHighBlockItem(block, prop), properties);
	}

	private static Item signBlock(Block block, String name, Block wallBlock) {
		return signBlock(block, name, wallBlock, new Item.Properties());
	}

	private static Item signBlock(Block block, String name, Block wallBlock, Item.Properties properties) {
		return registerItem(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(WellspringMod.MODID, name)), prop -> new StandingAndWallBlockItem(block, wallBlock, Direction.DOWN, prop), properties);
	}

	private static Item hangingSignBlock(Block block, String name, Block wallBlock) {
		return hangingSignBlock(block, name, wallBlock, new Item.Properties());
	}

	private static Item hangingSignBlock(Block block, String name, Block wallBlock, Item.Properties properties) {
		return registerItem(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(WellspringMod.MODID, name)), prop -> new HangingSignItem(block, wallBlock, prop), properties);
	}

	private static Item registerItem(final ResourceKey<Item> id, final Function<Item.Properties, Item> itemFactory, final Item.Properties properties) {
		Item item = (Item) itemFactory.apply(properties.setId(id));
		if (item instanceof BlockItem blockItem) {
			blockItem.registerBlocks(Item.BY_BLOCK, item);
		}
		return (Item) Registry.register(BuiltInRegistries.ITEM, id, item);
	}
}