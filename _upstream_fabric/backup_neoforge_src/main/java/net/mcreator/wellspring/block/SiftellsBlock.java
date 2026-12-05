package net.mcreator.wellspring.block;

import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Block;

public class SiftellsBlock extends Block {
	public SiftellsBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.SHROOMLIGHT).strength(1.6f, 10f).instrument(NoteBlockInstrument.CHIME));
	}
}