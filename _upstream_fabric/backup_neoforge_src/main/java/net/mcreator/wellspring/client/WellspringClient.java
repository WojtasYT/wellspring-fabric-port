package net.mcreator.wellspring.client;

import net.mcreator.wellspring.souls.WellspringSouls;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/**
 * Rejestracja providerow czasteczek - TYLKO klient.
 *
 * value = Dist.CLIENT jest tu obowiazkowe: RegisterParticleProvidersEvent istnieje
 * wylacznie po stronie klienta, a FML skanuje adnotowane klasy takze na serwerze
 * dedykowanym. Bez tego filterka serwer probowalby zaladowac klasy klienckie.
 *
 * W 26.1.2 adnotacja @EventBusSubscriber ma tylko value() (Dist[]) i modid() -
 * nie ma juz parametru bus, bo NeoForge rozpoznaje magistrale po typie zdarzenia
 * (IModBusEvent -> mod bus). RegisterParticleProvidersEvent jest IModBusEvent.
 */
@EventBusSubscriber(modid = "wellspring", value = Dist.CLIENT)
public class WellspringClient {

	@SubscribeEvent
	public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
		if (WellspringSouls.ICHOR_DRIP == null) {
			return;
		}
		// ParticleResources$SpriteParticleRegistration jest package-private w surowym
		// client.jar, ale NeoForge ma w META-INF/accesstransformer.cfg wpis
		// "public net.minecraft.client.particle.ParticleResources$SpriteParticleRegistration",
		// wiec w normalnym buildzie (MCreator/Gradle + NeoForge) ten method reference
		// kompiluje sie bez problemu.
		event.registerSpriteSet(WellspringSouls.ICHOR_DRIP, IchorDripParticle.Provider::new);
	}
}
