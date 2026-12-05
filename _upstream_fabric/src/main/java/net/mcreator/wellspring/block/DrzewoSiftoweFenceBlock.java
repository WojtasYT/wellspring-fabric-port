package net.mcreator.wellspring.block;

import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.FenceBlock;

import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;

public class DrzewoSiftoweFenceBlock extends FenceBlock {
	public DrzewoSiftoweFenceBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.WOOD).strength(2f, 3f).ignitedByLava().instrument(NoteBlockInstrument.BASS).forceSolidOn());
		FlammableBlockRegistry.getDefaultInstance().add(this, 20, 5);
	}
}