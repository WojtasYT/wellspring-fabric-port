package net.mcreator.wellspring.client.portal;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;

import net.mcreator.wellspring.portal.ThesiftPortalBlockEntity;
import net.mcreator.wellspring.portal.PortalRect;

/**
 * Rysuje KAZDY blok portalu jako wlasny wycinek jednej wspolnej tekstury calego portalu
 * (shader na CPU -> DynamicTexture). Blok ma swoj wycinek od razu po pojawieniu sie.
 * Geometria odpowiada starym modelom: plyta 4/16 (od 6/16 do 10/16), dwie sciany.
 */
public class ThesiftPortalRenderer implements BlockEntityRenderer<ThesiftPortalBlockEntity, ThesiftPortalRenderer.State> {
	private static final float A = 6f / 16f, B = 10f / 16f;

	public static class State extends BlockEntityRenderState {
		public Identifier texture;
		public Direction.Axis axis;
		public int ih, w, iyTop, h;
	}

	public ThesiftPortalRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(ThesiftPortalBlockEntity be, State state, float partialTick, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumbling) {
		BlockEntityRenderState.extractBase(be, state, crumbling);
		state.texture = null;
		Level level = be.getLevel();
		if (level == null)
			return;
		BlockState bs = be.getBlockState();
		if (!bs.hasProperty(BlockStateProperties.HORIZONTAL_AXIS))
			return;
		Direction.Axis axis = bs.getValue(BlockStateProperties.HORIZONTAL_AXIS);
		BlockPos pos = be.getBlockPos();
		long now = level.getGameTime();
		if (be.rectCache == null || now - be.rectCacheTick > 40 || be.rectCache.axis() != axis) {
			be.rectCache = PortalRect.find(level, pos, axis);
			be.rectCacheTick = now;
		}
		PortalRect r = be.rectCache;
		PortalTextures.Group g = PortalTextures.get(level, r, partialTick);
		state.texture = g.id;
		state.axis = axis;
		state.w = r.w();
		state.h = r.h();
		state.ih = (axis == Direction.Axis.X ? pos.getX() : pos.getZ()) - r.minH();
		state.iyTop = (r.h() - 1) - (pos.getY() - r.minY());
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.texture == null)
			return;
		RenderType type = RenderTypes.entityTranslucent(state.texture);
		final int light = 0xF000F0; // pelna jasnosc (15,15)
		final float v0 = (float) state.iyTop / state.h, v1 = (float) (state.iyTop + 1) / state.h;
		final float uPos0 = (float) state.ih / state.w, uPos1 = (float) (state.ih + 1) / state.w;
		// sciany, dla ktorych "prawo" to malejaca wspolrzedna, dostaja lustrzany wycinek, zeby obraz byl ciagly
		final float uNeg0 = (float) (state.w - 1 - state.ih) / state.w, uNeg1 = (float) (state.w - state.ih) / state.w;
		final boolean alongZ = state.axis == Direction.Axis.Z;
		collector.submitCustomGeometry(poseStack, type, (pose, buf) -> {
			if (alongZ) {
				// os Z: plaszczyzna x = const; zachodnia (x=A, normalna -x), wschodnia (x=B, normalna +x)
				quad(buf, pose, light, A, 0, 0, A, 0, 1, A, 1, 1, A, 1, 0, uPos0, uPos1, v0, v1, -1, 0, 0);
				quad(buf, pose, light, B, 0, 1, B, 0, 0, B, 1, 0, B, 1, 1, uNeg0, uNeg1, v0, v1, 1, 0, 0);
			} else {
				// os X: plaszczyzna z = const; polnocna (z=A, normalna -z), poludniowa (z=B, normalna +z)
				quad(buf, pose, light, 1, 0, A, 0, 0, A, 0, 1, A, 1, 1, A, uNeg0, uNeg1, v0, v1, 0, 0, -1);
				quad(buf, pose, light, 0, 0, B, 1, 0, B, 1, 1, B, 0, 1, B, uPos0, uPos1, v0, v1, 0, 0, 1);
			}
		});
	}

	/** Wierzcholki: lewy-dol, prawy-dol, prawy-gora, lewy-gora (patrzac na sciane z zewnatrz). */
	private static void quad(VertexConsumer b, PoseStack.Pose pose, int light, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float u0, float u1, float v0, float v1,
			float nx, float ny, float nz) {
		vtx(b, pose, light, x0, y0, z0, u0, v1, nx, ny, nz);
		vtx(b, pose, light, x1, y1, z1, u1, v1, nx, ny, nz);
		vtx(b, pose, light, x2, y2, z2, u1, v0, nx, ny, nz);
		vtx(b, pose, light, x3, y3, z3, u0, v0, nx, ny, nz);
	}

	private static void vtx(VertexConsumer b, PoseStack.Pose pose, int light, float x, float y, float z, float u, float v, float nx, float ny, float nz) {
		b.addVertex(pose, x, y, z).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
	}
}
