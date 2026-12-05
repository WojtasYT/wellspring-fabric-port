/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.wellspring.init;

import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.Registry;

import net.mcreator.wellspring.WellspringMod;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;

public class WellspringModParticleTypes {
	public static final SimpleParticleType PORTALNOTEBLUE = FabricParticleTypes.simple();

	public static void load() {
		register("portalnoteblue", PORTALNOTEBLUE);
	}

	private static void register(String registryname, SimpleParticleType element) {
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(WellspringMod.MODID, registryname), element);
	}
}