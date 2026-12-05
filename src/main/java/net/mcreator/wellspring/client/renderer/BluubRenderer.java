package net.mcreator.wellspring.client.renderer;

import net.mcreator.wellspring.entity.BluubEntity;
import net.mcreator.wellspring.entity.BluubVariants;
import net.mcreator.wellspring.entity.model.BluubModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;

public class BluubRenderer extends GeoEntityRenderer<BluubEntity, LivingEntityRenderState> {
	public BluubRenderer(EntityRendererProvider.Context context) {
		super(context, new BluubModel());
		this.shadowRadius = 0.6f;
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState renderState) {
		return BluubVariants.TEXTURE_DEFAULT;
	}
}