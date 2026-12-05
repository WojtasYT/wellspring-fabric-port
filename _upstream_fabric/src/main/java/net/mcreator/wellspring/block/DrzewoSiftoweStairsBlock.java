package net.mcreator.wellspring.block;

import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Blocks;

import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;

public class DrzewoSiftoweStairsBlock extends StairBlock {
	public DrzewoSiftoweStairsBlock(BlockBehaviour.Properties properties) {
		super(Blocks.AIR.defaultBlockState(), properties.sound(SoundType.WOOD).strength(2f, 3f).ignitedByLava().instrument(NoteBlockInstrument.BASS));
		FlammableBlockRegistry.getDefaultInstance().add(this, 20, 5);
	}

	@Override
	public float getExplosionResistance() {
		return 3f;
	}
}