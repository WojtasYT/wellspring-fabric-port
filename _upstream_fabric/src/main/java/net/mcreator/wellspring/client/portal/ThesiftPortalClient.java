package net.mcreator.wellspring.client.portal;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.mcreator.wellspring.portal.ThesiftPortalBlockEntities;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public final class ThesiftPortalClient {
        private ThesiftPortalClient() {
        }

        public static void init() {
                BlockEntityRenderers.register(ThesiftPortalBlockEntities.THESIFT_PORTAL, ThesiftPortalRenderer::new);
                ClientTickEvents.END_CLIENT_TICK.register(client -> PortalTextures.onClientTick());
                ClientLifecycleEvents.CLIENT_STOPPING.register(client -> PortalTextures.closeAll());
        }
}