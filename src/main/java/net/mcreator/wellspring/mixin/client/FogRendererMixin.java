package net.mcreator.wellspring.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.mcreator.wellspring.fluid.IchorFluid;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class FogRendererMixin {
	@Inject(method = "computeFogColor", at = @At("RETURN"))
	private void wellspring$ichorFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f dest, CallbackInfo ci) {
		if (level.getFluidState(camera.blockPosition()).getType() instanceof IchorFluid) {
			dest.set(0.9607843F, 0.9411765F, 0.5764706F, 1.0F);
		}
	}
}
