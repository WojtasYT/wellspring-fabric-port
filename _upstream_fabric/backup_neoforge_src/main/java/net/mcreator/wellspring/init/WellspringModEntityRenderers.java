/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.wellspring.init;

import net.minecraft.client.renderer.entity.BoatRenderer;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;

@Environment(EnvType.CLIENT)
public class WellspringModEntityRenderers {
	public static void clientLoad() {
		EntityRendererRegistry.register(WellspringModEntities.DRZEWO_SIFTOWE_BOAT, context -> new BoatRenderer(context, WellspringModModels.DRZEWO_SIFTOWE_BOAT_LAYER_LOCATION));
		EntityRendererRegistry.register(WellspringModEntities.DRZEWO_SIFTOWE_CHEST_BOAT, context -> new BoatRenderer(context, WellspringModModels.DRZEWO_SIFTOWE_CHEST_BOAT_LAYER_LOCATION));
	}
}