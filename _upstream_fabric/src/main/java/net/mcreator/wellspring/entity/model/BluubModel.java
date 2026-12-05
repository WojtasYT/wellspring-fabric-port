package net.mcreator.wellspring.entity.model;

import net.mcreator.wellspring.entity.BluubEntity;
import net.mcreator.wellspring.entity.BluubVariants;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class BluubModel extends GeoModel<BluubEntity> {
	@Override
	public Identifier getModelResource(GeoRenderState renderState) {
		return BluubVariants.MODEL;
	}

	@Override
	public Identifier getTextureResource(GeoRenderState renderState) {
		return BluubVariants.TEXTURE_DEFAULT;
	}

	@Override
	public Identifier getAnimationResource(BluubEntity animatable) {
		return BluubVariants.ANIMATION;
	}
}