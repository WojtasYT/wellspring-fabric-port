package net.mcreator.wellspring.worldgen;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Rejestracja wlasnej cechy worldgenu wellspring:ichor_pool.
 *
 * Celowo w OSOBNYM pliku (a nie w klasie moda), zeby MCreator nie nadpisal go przy regeneracji.
 * Rejestracja idzie przez RegisterEvent na mod busie - nie trzeba ruszac WellspringMod.java.
 */
@EventBusSubscriber(modid = "wellspring")
public class WellspringModFeatures {

	public static final IchorPoolFeature ICHOR_POOL = new IchorPoolFeature(IchorPoolFeature.Configuration.CODEC);

	@SubscribeEvent
	public static void onRegister(RegisterEvent event) {
		event.register(Registries.FEATURE, Identifier.fromNamespaceAndPath("wellspring", "ichor_pool"), () -> ICHOR_POOL);
	}
}
