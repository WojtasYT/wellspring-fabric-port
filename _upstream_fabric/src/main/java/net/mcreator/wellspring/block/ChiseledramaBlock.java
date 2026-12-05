package net.mcreator.wellspring.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;

public class ChiseledramaBlock extends Block {
	public ChiseledramaBlock(BlockBehaviour.Properties properties) {
		super(properties.strength(2f, 18f).lightLevel(blockstate -> 12).postProcess((bs, br, bp) -> bp).emissiveRendering(bs -> true));
	}
}