package net.mcreator.wellspring.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;

public class CzerwonysculkBlock extends Block {
	public CzerwonysculkBlock(BlockBehaviour.Properties properties) {
		super(properties.strength(1f, 10f));
	}
}