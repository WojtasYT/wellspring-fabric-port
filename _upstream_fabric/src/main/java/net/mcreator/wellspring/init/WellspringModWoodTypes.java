/*
* MCreator note: This file will be REGENERATED on each build.
*/
package net.mcreator.wellspring.init;

import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.resources.Identifier;

import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;

public class WellspringModWoodTypes {
	public static final WoodType DRZEWO_SIFTOWE_SIGN_WOOD_TYPE = WoodTypeBuilder.copyOf(WoodType.OAK).register(Identifier.parse("wellspring:drzewo_siftowe_sign"), BlockSetType.OAK);
	public static final WoodType DRZEWO_SIFTOWE_HANGING_SIGN_WOOD_TYPE = WoodTypeBuilder.copyOf(WoodType.OAK).register(Identifier.parse("wellspring:drzewo_siftowe_hanging_sign"), BlockSetType.OAK);

	public static void load() {
		BlockEntityTypes.SIGN.addValidBlock(WellspringModBlocks.DRZEWO_SIFTOWE_SIGN);
		BlockEntityTypes.SIGN.addValidBlock(WellspringModBlocks.DRZEWO_SIFTOWE_WALL_SIGN);
		BlockEntityTypes.HANGING_SIGN.addValidBlock(WellspringModBlocks.DRZEWO_SIFTOWE_HANGING_SIGN);
		BlockEntityTypes.HANGING_SIGN.addValidBlock(WellspringModBlocks.DRZEWO_SIFTOWE_WALL_HANGING_SIGN);
	}
}