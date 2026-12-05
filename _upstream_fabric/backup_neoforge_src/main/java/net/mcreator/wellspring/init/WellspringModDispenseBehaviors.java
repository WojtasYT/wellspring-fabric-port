/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.wellspring.init;

import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.core.dispenser.BoatDispenseItemBehavior;

public class WellspringModDispenseBehaviors {
	public static void load() {
		DispenserBlock.registerBehavior(WellspringModItems.DRZEWO_SIFTOWE_BOAT, new BoatDispenseItemBehavior(WellspringModEntities.DRZEWO_SIFTOWE_BOAT));
		DispenserBlock.registerBehavior(WellspringModItems.DRZEWO_SIFTOWE_CHEST_BOAT, new BoatDispenseItemBehavior(WellspringModEntities.DRZEWO_SIFTOWE_CHEST_BOAT));
	}
}