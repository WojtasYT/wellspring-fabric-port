package net.mcreator.wellspring.souls;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;

import net.mcreator.wellspring.WellspringMod;
import net.mcreator.wellspring.init.WellspringModParticleTypes;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class WellspringParticles {
	public static SimpleParticleType SIFT_MOTE;
	public static SimpleParticleType ICHOR_DRIP;

	public static void load() {
		ICHOR_DRIP = Registry.register(
				BuiltInRegistries.PARTICLE_TYPE,
				Identifier.fromNamespaceAndPath(WellspringMod.MODID, "ichor_drip"),
				FabricParticleTypes.simple(true)
		);
		SIFT_MOTE = WellspringModParticleTypes.SIFT_MOTE;
	}
}
