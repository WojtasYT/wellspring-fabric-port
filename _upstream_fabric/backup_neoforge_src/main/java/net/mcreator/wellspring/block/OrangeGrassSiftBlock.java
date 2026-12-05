package net.mcreator.wellspring.block;

import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.client.color.block.BlockTintSources;

import net.mcreator.wellspring.init.WellspringModBlocks;

import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;

import java.util.List;

public class OrangeGrassSiftBlock extends FlowerBlock {
	public OrangeGrassSiftBlock(BlockBehaviour.Properties properties) {
		super(MobEffects.SPEED, 100, properties.mapColor(MapColor.PLANT).sound(SoundType.GRASS).instabreak().noCollision().pushReaction(PushReaction.POPPED));
		FlammableBlockRegistry.getDefaultInstance().add(this, 100, 60);
	}

	public static void blockColorLoad() {
		BlockColorRegistry.register(List.of(BlockTintSources.grass()), WellspringModBlocks.ORANGE_GRASS_SIFT);
	}
}