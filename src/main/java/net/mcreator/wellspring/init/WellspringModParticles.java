package net.mcreator.wellspring.init;

import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;

import net.mcreator.wellspring.client.IchorDripParticle;
import net.mcreator.wellspring.client.SiftMoteParticle;
import net.mcreator.wellspring.client.particle.PortalnoteblueParticle;
import net.mcreator.wellspring.souls.WellspringParticles;

public class WellspringModParticles {
	public static void clientLoad() {
		ParticleProviderRegistry registry = ParticleProviderRegistry.getInstance();
		registry.register(WellspringModParticleTypes.PORTALNOTEBLUE, PortalnoteblueParticle::provider);
		registry.register(WellspringModParticleTypes.SIFT_MOTE, SiftMoteParticle.Provider::new);
		registry.register(WellspringParticles.ICHOR_DRIP, IchorDripParticle.Provider::new);
	}
}
