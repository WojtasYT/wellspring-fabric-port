/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.wellspring.init;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;

import net.mcreator.wellspring.WellspringMod;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

public class WellspringModTabs {
	public static ResourceKey<CreativeModeTab> TAB_WELLSPRING = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(WellspringMod.MODID, "wellspring"));

	public static void load() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TAB_WELLSPRING,
				CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0).title(Component.translatable("item_group.wellspring.wellspring")).icon(() -> new ItemStack(WellspringModBlocks.PINKSIFTGRASSBLOCK)).displayItems((parameters, tabData) -> {
					tabData.accept(WellspringModItems.ICHOR_BUCKET);
					tabData.accept(WellspringModBlocks.ZDROWYSCULK.asItem());
					tabData.accept(WellspringModBlocks.CLEARSCULK.asItem());
					tabData.accept(WellspringModBlocks.CZERWONYSCULK.asItem());
					tabData.accept(WellspringModBlocks.CHISELEDRAMA.asItem());
					tabData.accept(WellspringModBlocks.SIFTGRASS.asItem());
					tabData.accept(WellspringModBlocks.SIFTSCULK.asItem());
					tabData.accept(WellspringModBlocks.SIFTELLS.asItem());
					tabData.accept(WellspringModBlocks.NOTEBLOCKFIOLETOWY.asItem());
					tabData.accept(WellspringModBlocks.NOTEBLOCKCZERWONY.asItem());
					tabData.accept(WellspringModItems.ENDCITYVAULTKEY);
					tabData.accept(WellspringModBlocks.NOTEBLOCKZOLTY.asItem());
					tabData.accept(WellspringModBlocks.NOTEBLOCKZIELONY.asItem());
					tabData.accept(WellspringModBlocks.NOTEBLOCKNIEBIESKI.asItem());
					tabData.accept(WellspringModBlocks.PINKSIFTGRASSBLOCK.asItem());
					tabData.accept(WellspringModBlocks.PINKSIFTDEFAULTBLOCK.asItem());
					tabData.accept(WellspringModBlocks.BASTION_VAULT.asItem());
					tabData.accept(WellspringModItems.BASTIONVAULTKEY);
					tabData.accept(WellspringModBlocks.ROSEATEGRASS.asItem());
					tabData.accept(WellspringModItems.BLUUB_SPAWN_EGG);
					tabData.accept(WellspringModItems.SEEDLING_SPAWN_EGG);
					tabData.accept(WellspringModBlocks.ANCIENT_VAULT.asItem());
					tabData.accept(WellspringModItems.ANCIENTVAULTKEY);
					tabData.accept(WellspringModBlocks.JUNGLE_VAULT.asItem());
					tabData.accept(WellspringModItems.JUNGLEVAULTKEY);
					tabData.accept(WellspringModItems.FORTRESSVAULTKEY);
					tabData.accept(WellspringModBlocks.FORTRESSVAULT.asItem());
					tabData.accept(WellspringModBlocks.BLOCKOFSOULS.asItem());
					tabData.accept(WellspringModBlocks.POLISHEDCLEARSCULK.asItem());
					tabData.accept(WellspringModBlocks.ORANGE_GRASS_SIFT.asItem());
				}).build());
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(tabData -> {
			tabData.accept(WellspringModItems.THESIFT);
			tabData.accept(WellspringModItems.DRZEWO_SIFTOWE_BOAT);
			tabData.accept(WellspringModItems.DRZEWO_SIFTOWE_CHEST_BOAT);
		});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(tabData -> {
			tabData.accept(WellspringModBlocks.SIFTGRASS.asItem());
			tabData.accept(WellspringModBlocks.DRZEWO_SIFTOWE_LEAVES.asItem());
			tabData.accept(WellspringModBlocks.SIFTWOODVINE.asItem());
			tabData.accept(WellspringModBlocks.ROSEATEGRASS.asItem());
			tabData.accept(WellspringModBlocks.ORANGE_GRASS_SIFT.asItem());
		});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(tabData -> {
			tabData.accept(WellspringModBlocks.DRZEWO_SIFTOWE_LOG.asItem());
			tabData.accept(WellspringModBlocks.DRZEWO_SIFTOWE_WOOD.asItem());
			tabData.accept(WellspringModBlocks.STRIPPED_DRZEWO_SIFTOWE_LOG.asItem());
			tabData.accept(WellspringModBlocks.STRIPPED_DRZEWO_SIFTOWE_WOOD.asItem());
			tabData.accept(WellspringModBlocks.DRZEWO_SIFTOWE_PLANKS.asItem());
			tabData.accept(WellspringModBlocks.DRZEWO_SIFTOWE_STAIRS.asItem());
			tabData.accept(WellspringModBlocks.DRZEWO_SIFTOWE_SLAB.asItem());
			tabData.accept(WellspringModBlocks.DRZEWO_SIFTOWE_FENCE.asItem());
			tabData.accept(WellspringModBlocks.DRZEWO_SIFTOWE_FENCE_GATE.asItem());
			tabData.accept(WellspringModBlocks.DRZEWO_SIFTOWE_DOOR.asItem());
			tabData.accept(WellspringModBlocks.DRZEWO_SIFTOWE_TRAPDOOR.asItem());
			tabData.accept(WellspringModBlocks.DRZEWO_SIFTOWE_PRESSURE_PLATE.asItem());
			tabData.accept(WellspringModBlocks.DRZEWO_SIFTOWE_BUTTON.asItem());
		});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(tabData -> {
			tabData.accept(WellspringModBlocks.DRZEWO_SIFTOWE_SIGN.asItem());
			tabData.accept(WellspringModBlocks.DRZEWO_SIFTOWE_HANGING_SIGN.asItem());
		});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.OP_BLOCKS).register(tabData -> {
			tabData.accept(WellspringModBlocks.ENDCITYVAULT.asItem(), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
		});
	}
}