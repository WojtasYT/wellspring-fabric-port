package net.mcreator.wellspring.block;

import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.SoundType;

import net.mcreator.wellspring.init.WellspringModWoodTypes;

public class DrzewoSiftoweSignBlock extends StandingSignBlock {
	public DrzewoSiftoweSignBlock(BlockBehaviour.Properties properties) {
		super(WellspringModWoodTypes.DRZEWO_SIFTOWE_SIGN_WOOD_TYPE, properties.sound(SoundType.WOOD).strength(1f).noCollision().ignitedByLava().instrument(NoteBlockInstrument.BASS).forceSolidOn());
	}
}