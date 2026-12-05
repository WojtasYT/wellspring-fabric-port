package net.mcreator.wellspring.block;

import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.LiquidBlock;

import net.mcreator.wellspring.init.WellspringModFluids;

import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;

public class IchorBlock extends LiquidBlock {
	public IchorBlock(BlockBehaviour.Properties properties) {
		super(WellspringModFluids.ICHOR, properties.mapColor(MapColor.WARPED_STEM).strength(100f).postProcess((bs, br, bp) -> bp).emissiveRendering(bs -> true).ignitedByLava().noCollision().noLootTable().liquid().pushReaction(PushReaction.POPPED)
				.sound(SoundType.EMPTY).replaceable());
		FlammableBlockRegistry.getDefaultInstance().add(this, 1, 2);
	}

	@Override
	public int getLightDampening(BlockState state) {
		return 14;
	}
}