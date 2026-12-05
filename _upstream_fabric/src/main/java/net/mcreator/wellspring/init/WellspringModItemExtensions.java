/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.wellspring.init;

import net.minecraft.world.item.component.Compostable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;

import net.mcreator.wellspring.WellspringMod;

import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;

public class WellspringModItemExtensions {
	public static void load() {
		DefaultItemComponentEvents.MODIFY.register(context -> {
			context.modify(WellspringModBlocks.DRZEWO_SIFTOWE_LEAVES.asItem(),
					builder -> builder.set(DataComponents.COMPOSTABLE, new Compostable(ResourceKey.create(Registries.CONTEXT_INT_PROVIDER, Identifier.fromNamespaceAndPath(WellspringMod.MODID, "compostable/drzewo_siftowe_leaves_composting")))));
		});
	}
}