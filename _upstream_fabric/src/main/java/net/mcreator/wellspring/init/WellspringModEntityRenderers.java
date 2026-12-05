package net.mcreator.wellspring.init;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.mcreator.wellspring.client.renderer.BluubRenderer;
import net.mcreator.wellspring.client.renderer.SeedlingRenderer;

public class WellspringModEntityRenderers {
	public static void clientLoad() {
		EntityRendererRegistry.register(WellspringModEntities.BLUUB, BluubRenderer::new);
		EntityRendererRegistry.register(WellspringModEntities.SEEDLING, SeedlingRenderer::new);
	}
}