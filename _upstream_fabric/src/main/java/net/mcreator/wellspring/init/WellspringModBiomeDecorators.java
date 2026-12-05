/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.wellspring.init;

import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;

import net.mcreator.wellspring.world.features.treedecorators.BiomtorchTrunkDecorator;
import net.mcreator.wellspring.world.features.treedecorators.BiomtorchLeaveDecorator;
import net.mcreator.wellspring.WellspringMod;

public class WellspringModBiomeDecorators {
	public static void load() {
		register("biomtorch_tree_leave_decorator", BiomtorchLeaveDecorator.DECORATOR_TYPE);
		register("biomtorch_tree_trunk_decorator", BiomtorchTrunkDecorator.DECORATOR_TYPE);
	}

	private static void register(String registryname, TreeDecoratorType<?> treeDecoratorType) {
		Registry.register(BuiltInRegistries.TREE_DECORATOR_TYPE, Identifier.fromNamespaceAndPath(WellspringMod.MODID, registryname), treeDecoratorType);
	}
}