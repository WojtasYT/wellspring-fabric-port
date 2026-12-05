package net.mcreator.wellspring.client;

import net.mcreator.wellspring.souls.WellspringParticles;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Provider dla wellspring:sift_mote - TYLKO klient.
 *
 * Osobny plik (zamiast dopisku w WellspringClient) z tego samego powodu co
 * WellspringParticles: cała funkcja pyłków siedzi w nowych plikach, więc
 * pominięcie starego pliku przy aktualizacji niczego nie psuje.
 *
 * BEZ zarejestrowania providera cząsteczka w ogóle się NIE narysuje - i co
 * gorsza, stanie się to CAŁKOWICIE CISZĄ: ParticleEngine.add() dostaje null
 * z createParticle i po prostu nie dodaje cząsteczki, bez żadnego błędu.
 * Dlatego ten plik loguje, czy rejestracja się odbyła.
 *
 * value = Dist.CLIENT jest obowiązkowe: RegisterParticleProvidersEvent istnieje
 * tylko po stronie klienta, a FML skanuje adnotowane klasy także na serwerze.
 */
@EventBusSubscriber(modid = "wellspring", value = Dist.CLIENT)
public class WellspringClientParticles {

	private static final Logger LOGGER = LoggerFactory.getLogger("wellspring/siftmotes");

	@SubscribeEvent
	public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
		if (WellspringParticles.SIFT_MOTE == null) {
			LOGGER.error("SiftMotes: RegisterParticleProvidersEvent przyszedł, ale "
					+ "WellspringParticles.SIFT_MOTE jest null - rejestracja typu się nie udała, "
					+ "więc provider też nie zostanie zarejestrowany. Cząsteczki będą niewidoczne.");
			return;
		}
		// ParticleResources$SpriteParticleRegistration jest package-private w surowym
		// client.jarze, ale NeoForge ma w META-INF/accesstransformer.cfg wpis
		// "public ...ParticleResources$SpriteParticleRegistration", więc w normalnym
		// buildzie ten method reference kompiluje się bez problemu.
		event.registerSpriteSet(WellspringParticles.SIFT_MOTE, SiftMoteParticle.Provider::new);
	}
}
