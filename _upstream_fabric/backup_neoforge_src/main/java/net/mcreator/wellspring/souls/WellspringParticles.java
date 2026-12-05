package net.mcreator.wellspring.souls;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Rejestracja typu cząsteczki wellspring:sift_mote.
 *
 * Osobny plik ZAMIAST dopisku w WellspringSouls - celowo. Cała funkcja pyłków Siftu
 * siedzi wyłącznie w NOWYCH plikach, więc jeśli przy aktualizacji pominiesz któryś
 * ze STARYCH plików, build się nie wysypie (to był dokładnie błąd
 * "cannot find symbol: variable SIFT_MOTE").
 *
 * RegisterEvent leci na OBU stronach (rejestry są synchronizowane), więc ta klasa
 * NIE ma filtra Dist i musi działać także na serwerze dedykowanym.
 */
@EventBusSubscriber(modid = "wellspring")
public class WellspringParticles {

	public static SimpleParticleType SIFT_MOTE;

	/** Konstruktor SimpleParticleType jest protected - stąd mała klasa dziedzicząca. */
	public static final class SimpleType extends SimpleParticleType {

		public SimpleType() {
			super(true);
		}
	}

	@SubscribeEvent
	public static void onRegister(RegisterEvent event) {
		if (Registries.PARTICLE_TYPE.equals(event.getRegistryKey())) {
			event.register(Registries.PARTICLE_TYPE,
					Identifier.fromNamespaceAndPath("wellspring", "sift_mote"),
					() -> SIFT_MOTE = new SimpleType());
		}
	}
}
