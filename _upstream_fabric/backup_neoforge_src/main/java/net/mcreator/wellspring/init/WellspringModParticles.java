/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.wellspring.init;

import net.mcreator.wellspring.client.particle.PortalnoteblueParticle;

import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;

@Environment(EnvType.CLIENT)
public class WellspringModParticles {
	public static void clientLoad() {
		ParticleProviderRegistry.getInstance().register(WellspringModParticleTypes.PORTALNOTEBLUE, PortalnoteblueParticle::provider);
	}
}