/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.wellspring.init;

import net.minecraft.resources.Identifier;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.model.geom.ModelLayerLocation;

import net.mcreator.wellspring.client.model.Modelsifter_bearded;
import net.mcreator.wellspring.client.model.Modelsifter_baby;
import net.mcreator.wellspring.client.model.Modelblub;

import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;

@Environment(EnvType.CLIENT)
public class WellspringModModels {
	public static final ModelLayerLocation DRZEWO_SIFTOWE_BOAT_LAYER_LOCATION = new ModelLayerLocation(Identifier.parse("wellspring:boat/drzewo_siftowe_boat"), "main");
	public static final ModelLayerLocation DRZEWO_SIFTOWE_CHEST_BOAT_LAYER_LOCATION = new ModelLayerLocation(Identifier.parse("wellspring:chest_boat/drzewo_siftowe_chest_boat"), "main");

	public static void clientLoad() {
		ModelLayerRegistry.registerModelLayer(Modelsifter_bearded.LAYER_LOCATION, Modelsifter_bearded::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(Modelblub.LAYER_LOCATION, Modelblub::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(Modelsifter_baby.LAYER_LOCATION, Modelsifter_baby::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(DRZEWO_SIFTOWE_BOAT_LAYER_LOCATION, BoatModel::createBoatModel);
		ModelLayerRegistry.registerModelLayer(DRZEWO_SIFTOWE_CHEST_BOAT_LAYER_LOCATION, BoatModel::createChestBoatModel);
	}
}