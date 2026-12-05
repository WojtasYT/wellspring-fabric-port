package net.mcreator.wellspring.block;

import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.CeilingHangingSignBlock;

import net.mcreator.wellspring.init.WellspringModWoodTypes;

public class DrzewoSiftoweHangingSignBlock extends CeilingHangingSignBlock {
	public DrzewoSiftoweHangingSignBlock(BlockBehaviour.Properties properties) {
		super(WellspringModWoodTypes.DRZEWO_SIFTOWE_HANGING_SIGN_WOOD_TYPE, properties.sound(SoundType.HANGING_SIGN).strength(1f).noCollision().ignitedByLava().instrument(NoteBlockInstrument.BASS).forceSolidOn());
	}
}