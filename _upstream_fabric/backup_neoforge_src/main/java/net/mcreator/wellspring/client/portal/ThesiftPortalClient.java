package net.mcreator.wellspring.client.portal;

import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.mcreator.wellspring.portal.ThesiftPortalBlockEntities;

@EventBusSubscriber(Dist.CLIENT)
public class ThesiftPortalClient {
	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(ThesiftPortalBlockEntities.TYPE, ThesiftPortalRenderer::new);
	}

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		PortalTextures.cleanup();
	}
}
