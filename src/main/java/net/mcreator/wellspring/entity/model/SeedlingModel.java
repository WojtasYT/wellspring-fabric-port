package net.mcreator.wellspring.entity.model;

import net.mcreator.wellspring.WellspringMod;
import net.mcreator.wellspring.entity.SeedlingEntity;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class SeedlingModel extends GeoModel<SeedlingEntity> {
	@Override
	public Identifier getModelResource(GeoRenderState renderState) {
		return Identifier.fromNamespaceAndPath(WellspringMod.MODID, "geo/entity/seedling.geo.json");
	}

	@Override
	public Identifier getTextureResource(GeoRenderState renderState) {
		return Identifier.fromNamespaceAndPath(WellspringMod.MODID, "textures/entity/seedling.png");
	}

	@Override
	public Identifier getAnimationResource(SeedlingEntity animatable) {
		return Identifier.fromNamespaceAndPath(WellspringMod.MODID, "animations/entity/seedling.animation.json");
	}
}