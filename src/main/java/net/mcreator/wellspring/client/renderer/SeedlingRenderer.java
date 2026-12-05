package net.mcreator.wellspring.client.renderer;

import net.mcreator.wellspring.entity.SeedlingEntity;
import net.mcreator.wellspring.entity.model.SeedlingModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import com.geckolib.renderer.GeoEntityRenderer;

public class SeedlingRenderer extends GeoEntityRenderer<SeedlingEntity, LivingEntityRenderState> {
	public SeedlingRenderer(EntityRendererProvider.Context context) {
		super(context, new SeedlingModel());
		this.shadowRadius = 0.4f;
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState renderState) {
		return Identifier.fromNamespaceAndPath("wellspring", "textures/entity/seedling.png");
	}
}