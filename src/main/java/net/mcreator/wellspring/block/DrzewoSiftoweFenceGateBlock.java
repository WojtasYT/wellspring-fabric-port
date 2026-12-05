package net.mcreator.wellspring.block;

import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.FenceGateBlock;

import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;

public class DrzewoSiftoweFenceGateBlock extends FenceGateBlock {
	public DrzewoSiftoweFenceGateBlock(BlockBehaviour.Properties properties) {
		super(WoodType.OAK, properties.sound(SoundType.WOOD).strength(2f, 3f).ignitedByLava().instrument(NoteBlockInstrument.BASS).forceSolidOn());
		FlammableBlockRegistry.getDefaultInstance().add(this, 20, 5);
	}
}