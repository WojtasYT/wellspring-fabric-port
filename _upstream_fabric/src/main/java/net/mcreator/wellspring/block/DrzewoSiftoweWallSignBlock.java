package net.mcreator.wellspring.block;

import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.SoundType;

import net.mcreator.wellspring.init.WellspringModWoodTypes;
import net.mcreator.wellspring.init.WellspringModBlocks;

public class DrzewoSiftoweWallSignBlock extends WallSignBlock {
	public DrzewoSiftoweWallSignBlock(BlockBehaviour.Properties properties) {
		super(WellspringModWoodTypes.DRZEWO_SIFTOWE_SIGN_WOOD_TYPE, properties.sound(SoundType.WOOD).strength(1f).noCollision().ignitedByLava().instrument(NoteBlockInstrument.BASS).forceSolidOn()
				.overrideLootTable(WellspringModBlocks.DRZEWO_SIFTOWE_SIGN.getLootTable()).overrideDescription(WellspringModBlocks.DRZEWO_SIFTOWE_SIGN.getDescriptionId()));
	}
}