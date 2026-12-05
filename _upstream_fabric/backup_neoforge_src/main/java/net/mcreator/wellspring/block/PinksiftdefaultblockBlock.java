package net.mcreator.wellspring.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Block;

public class PinksiftdefaultblockBlock extends Block {
	public PinksiftdefaultblockBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.WOOL).strength(1.3f, 10f));
	}
}