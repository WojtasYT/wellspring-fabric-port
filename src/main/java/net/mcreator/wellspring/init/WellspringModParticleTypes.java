package net.mcreator.wellspring.init;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;

import net.mcreator.wellspring.WellspringMod;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class WellspringModParticleTypes {
	public static SimpleParticleType PORTALNOTEBLUE;
	public static SimpleParticleType SIFT_MOTE;

	public static void load() {
		PORTALNOTEBLUE = Registry.register(
				BuiltInRegistries.PARTICLE_TYPE,
				Identifier.fromNamespaceAndPath(WellspringMod.MODID, "portalnoteblue"),
				FabricParticleTypes.simple(false)
		);
		SIFT_MOTE = Registry.register(
				BuiltInRegistries.PARTICLE_TYPE,
				Identifier.fromNamespaceAndPath(WellspringMod.MODID, "sift_mote"),
				FabricParticleTypes.simple(true)
		);
	}
}
