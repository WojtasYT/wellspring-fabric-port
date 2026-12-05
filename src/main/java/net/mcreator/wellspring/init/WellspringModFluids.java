/*
 * MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.wellspring.init;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;

import net.mcreator.wellspring.fluid.IchorFluid;
import net.mcreator.wellspring.WellspringMod;

import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;

import java.util.function.Supplier;

public class WellspringModFluids {
	public static FlowingFluid ICHOR;
	public static FlowingFluid FLOWING_ICHOR;

	public static void load() {
		ICHOR = register("ichor", IchorFluid.Source::new);
		FLOWING_ICHOR = register("flowing_ichor", IchorFluid.Flowing::new);
		IchorFluid.load();
	}

	@Environment(EnvType.CLIENT)
	public static void clientLoad() {
		IchorFluid.clientLoad();
	}

	private static <F extends Fluid> F register(String registryname, Supplier<F> element) {
		return (F) Registry.register(BuiltInRegistries.FLUID, Identifier.fromNamespaceAndPath(WellspringMod.MODID, registryname), element.get());
	}
}