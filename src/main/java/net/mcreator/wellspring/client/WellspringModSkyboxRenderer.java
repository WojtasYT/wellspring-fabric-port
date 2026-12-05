package net.mcreator.wellspring.client;

import org.joml.Vector4f;
import org.joml.Vector3f;
import org.joml.Matrix4fStack;
import org.joml.Matrix4f;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelTerrainRenderContext;

import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.Minecraft;

import java.util.Optional;
import java.util.OptionalDouble;
import java.nio.ByteBuffer;

import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.buffers.Std140Builder;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.buffers.GpuBuffer;

import org.lwjgl.system.MemoryStack;

public class WellspringModSkyboxRenderer {
	private static GpuBuffer sunBuffer;
	private static GpuBuffer moonBuffer;
	private static GpuBuffer skyboxBuffer;
	private static GpuBuffer proceduralSkyBuffer;
	private static GpuBuffer timeBuffer;
	private static float wellspringTime = 0.0F;

	private static final ResourceKey<Level> THESIFT = ResourceKey.create(Registries.DIMENSION, Identifier.parse("wellspring:thesift"));

	// Pipeline oparty na GLOBALS_SNIPPET (DynamicTransforms + Projection + Globals). Bez blendu i bez depth state,
	// wiec nadpisuje to, co vanilla narysowala wczesniej w tle.
	public static final RenderPipeline WELLSPRING_SKY = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
			.withLocation(Identifier.fromNamespaceAndPath("wellspring", "pipeline/procedural_sky"))
			.withVertexShader(Identifier.fromNamespaceAndPath("wellspring", "core/wellspring_sky"))
			.withFragmentShader(Identifier.fromNamespaceAndPath("wellspring", "core/wellspring_sky"))
			.withUniform("WellspringTime", UniformType.UNIFORM_BUFFER)
			.withCull(false)
			.withVertexFormat(DefaultVertexFormat.POSITION, PrimitiveTopology.QUADS)
			.build();

	private static boolean initialized = false;

	public static void init() {
		if (initialized) {
			return;
		}
		initialized = true;
		RenderPipelines.register(WELLSPRING_SKY);
		LevelRenderEvents.BEFORE_RENDER_PASS.register(WellspringModSkyboxRenderer::renderSky);
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> closeBuffers());
	}

	private static void initBuffers() {
		if (sunBuffer == null)
			sunBuffer = buildSunBuffer();
		if (moonBuffer == null)
			moonBuffer = buildMoonBuffer();
		if (skyboxBuffer == null)
			skyboxBuffer = buildSkyboxBuffer();
		if (proceduralSkyBuffer == null)
			proceduralSkyBuffer = buildProceduralSkyBuffer();
		if (timeBuffer == null)
			timeBuffer = RenderSystem.getDevice().createBuffer(() -> "wellspring_time", 16 | 8, 16); // UNIFORM | COPY_DST
	}

	private static void closeBuffers() {
		if (sunBuffer != null) { sunBuffer.close(); sunBuffer = null; }
		if (moonBuffer != null) { moonBuffer.close(); moonBuffer = null; }
		if (skyboxBuffer != null) { skyboxBuffer.close(); skyboxBuffer = null; }
		if (proceduralSkyBuffer != null) { proceduralSkyBuffer.close(); proceduralSkyBuffer = null; }
		if (timeBuffer != null) { timeBuffer.close(); timeBuffer = null; }
	}

	public static void renderSky(LevelTerrainRenderContext context) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.player.level().dimension() != THESIFT) {
			return;
		}
		PoseStack poseStack = context instanceof LevelRenderContext lrc && lrc.poseStack() != null
				? lrc.poseStack()
				: new PoseStack();
		renderProceduralSky(context, poseStack);
	}

	private static GpuBufferSlice writeTimeUniform(float timeSeconds) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			ByteBuffer buf = Std140Builder.onStack(stack, 16).putFloat(timeSeconds).get();
			RenderSystem.getDevice().createCommandEncoder().writeToBuffer(timeBuffer.slice(), buf);
			return timeBuffer.slice();
		}
	}

	public static void renderProceduralSky(LevelTerrainRenderContext context, PoseStack poseStack) {
		initBuffers();
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null)
			return;

		wellspringTime = (mc.level.getGameTime() % 1_000_000L) / 20.0F;

		Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
		modelViewStack.pushMatrix();
		if ((modelViewStack.properties() & Matrix4f.PROPERTY_IDENTITY) != 0) {
			modelViewStack.rotation(mc.gameRenderer.getMainCamera().rotation());
		}
		modelViewStack.mul(poseStack.last().pose());

		GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(modelViewStack, new Vector4f(1.0F, 1.0F, 1.0F, 1.0F), new Vector3f(), new Matrix4f());
		GpuBufferSlice timeUniform = writeTimeUniform(wellspringTime);

		var mainTarget = context.gameRenderer().mainRenderTarget();
		GpuTextureView color = mainTarget.getColorTextureView();
		GpuTextureView depth = mainTarget.getDepthTextureView();
		var sequential = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
		GpuBuffer indexBuffer = sequential.getBuffer(36);

		try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "wellspring Procedural Sky", color, Optional.empty(), depth, OptionalDouble.empty())) {
			renderPass.setPipeline(RenderSystem.getCompiledPipeline(WELLSPRING_SKY));
			RenderSystem.bindDefaultUniforms(renderPass);
			renderPass.setUniform("DynamicTransforms", dynamicTransforms);
			renderPass.setUniform("WellspringTime", timeUniform);
			renderPass.setVertexBuffer(0, proceduralSkyBuffer.slice());
			renderPass.setIndexBuffer(indexBuffer, sequential.type());
			renderPass.drawIndexed(0, 0, 36, 1, 0);
		}

		modelViewStack.popMatrix();
	}

	public static void renderCustomSun(LevelTerrainRenderContext context, PoseStack poseStack, Identifier textureId) {
		initBuffers();
		Minecraft mc = Minecraft.getInstance();
		SkyRenderState state = context.levelState().skyRenderState;
		poseStack.pushPose();
		poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
		poseStack.mulPose(Axis.XP.rotation(state.sunAngle));
		Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
		modelViewStack.pushMatrix();
		if ((modelViewStack.properties() & Matrix4f.PROPERTY_IDENTITY) != 0) {
			modelViewStack.rotation(mc.gameRenderer.getMainCamera().rotation());
		}
		modelViewStack.mul(poseStack.last().pose());
		modelViewStack.translate(0.0F, 100.0F, 0.0F);
		modelViewStack.scale(30.0F, 1.0F, 30.0F);
		GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(modelViewStack, new Vector4f(1.0F, 1.0F, 1.0F, state.rainBrightness), new Vector3f(), new Matrix4f());
		var mainTarget = context.gameRenderer().mainRenderTarget();
		GpuTextureView color = mainTarget.getColorTextureView();
		GpuTextureView depth = mainTarget.getDepthTextureView();
		var sequential = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
		GpuBuffer indexBuffer = sequential.getBuffer(6);
		AbstractTexture texture = mc.getTextureManager().getTexture(textureId);
		try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "wellspring Sun", color, Optional.empty(), depth, OptionalDouble.empty())) {
			renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.CELESTIAL));
			RenderSystem.bindDefaultUniforms(renderPass);
			renderPass.setUniform("DynamicTransforms", dynamicTransforms);
			renderPass.setUniform("Sampler0", texture.getTextureView(), texture.getSampler());
			renderPass.setVertexBuffer(0, sunBuffer.slice());
			renderPass.setIndexBuffer(indexBuffer, sequential.type());
			renderPass.drawIndexed(0, 0, 6, 1, 0);
		}
		modelViewStack.popMatrix();
		poseStack.popPose();
	}

	public static void renderCustomMoon(LevelTerrainRenderContext context, PoseStack poseStack, Identifier textureId) {
		initBuffers();
		Minecraft mc = Minecraft.getInstance();
		SkyRenderState state = context.levelState().skyRenderState;
		poseStack.pushPose();
		poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
		poseStack.mulPose(Axis.XP.rotation(state.moonAngle));
		Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
		modelViewStack.pushMatrix();
		if ((modelViewStack.properties() & Matrix4f.PROPERTY_IDENTITY) != 0) {
			modelViewStack.rotation(mc.gameRenderer.getMainCamera().rotation());
		}
		modelViewStack.mul(poseStack.last().pose());
		modelViewStack.translate(0.0F, 100.0F, 0.0F);
		modelViewStack.scale(20.0F, 1.0F, 20.0F);
		GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(modelViewStack, new Vector4f(1.0F, 1.0F, 1.0F, state.rainBrightness), new Vector3f(), new Matrix4f());
		var mainTarget = context.gameRenderer().mainRenderTarget();
		GpuTextureView color = mainTarget.getColorTextureView();
		GpuTextureView depth = mainTarget.getDepthTextureView();
		var sequential = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
		GpuBuffer indexBuffer = sequential.getBuffer(6);
		AbstractTexture texture = mc.getTextureManager().getTexture(textureId);
		int baseVertex = state.moonPhase.index() * 4;
		try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "wellspring Moon", color, Optional.empty(), depth, OptionalDouble.empty())) {
			renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.CELESTIAL));
			RenderSystem.bindDefaultUniforms(renderPass);
			renderPass.setUniform("DynamicTransforms", dynamicTransforms);
			renderPass.setUniform("Sampler0", texture.getTextureView(), texture.getSampler());
			renderPass.setVertexBuffer(0, moonBuffer.slice());
			renderPass.setIndexBuffer(indexBuffer, sequential.type());
			renderPass.drawIndexed(0, baseVertex, 6, 1, 0);
		}
		modelViewStack.popMatrix();
		poseStack.popPose();
	}

	// Zachowane jako fallback / punkt odniesienia - nieuzywane.
	public static void renderCustomSkybox(LevelTerrainRenderContext context, PoseStack poseStack, Identifier textureId) {
		initBuffers();
		Minecraft mc = Minecraft.getInstance();
		Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
		modelViewStack.pushMatrix();
		if ((modelViewStack.properties() & Matrix4f.PROPERTY_IDENTITY) != 0) {
			modelViewStack.rotation(mc.gameRenderer.getMainCamera().rotation());
		}
		modelViewStack.mul(poseStack.last().pose());
		GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(modelViewStack, new Vector4f(1.0F, 1.0F, 1.0F, 1.0F), new Vector3f(), new Matrix4f());
		var mainTarget = context.gameRenderer().mainRenderTarget();
		GpuTextureView color = mainTarget.getColorTextureView();
		GpuTextureView depth = mainTarget.getDepthTextureView();
		var sequential = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
		GpuBuffer indexBuffer = sequential.getBuffer(36);
		AbstractTexture texture = mc.getTextureManager().getTexture(textureId);
		try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "wellspring Skybox", color, Optional.empty(), depth, OptionalDouble.empty())) {
			renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.END_SKY));
			RenderSystem.bindDefaultUniforms(renderPass);
			renderPass.setUniform("DynamicTransforms", dynamicTransforms);
			renderPass.setUniform("Sampler0", texture.getTextureView(), texture.getSampler());
			renderPass.setVertexBuffer(0, skyboxBuffer.slice());
			renderPass.setIndexBuffer(indexBuffer, sequential.type());
			renderPass.drawIndexed(0, 0, 36, 1, 0);
		}
		modelViewStack.popMatrix();
	}

	private static GpuBuffer buildSunBuffer() {
		VertexFormat format = DefaultVertexFormat.POSITION_TEX;
		try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(4 * format.getVertexSize())) {
			BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, format);
			bufferBuilder.addVertex(-1.0F, 0.0F, -1.0F).setUv(0.0F, 0.0F);
			bufferBuilder.addVertex(1.0F, 0.0F, -1.0F).setUv(1.0F, 0.0F);
			bufferBuilder.addVertex(1.0F, 0.0F, 1.0F).setUv(1.0F, 1.0F);
			bufferBuilder.addVertex(-1.0F, 0.0F, 1.0F).setUv(0.0F, 1.0F);
			try (MeshData mesh = bufferBuilder.buildOrThrow()) {
				return RenderSystem.getDevice().createBuffer(() -> "wellspring Sun", 32, mesh.vertexBuffer());
			}
		}
	}

	private static GpuBuffer buildMoonBuffer() {
		VertexFormat format = DefaultVertexFormat.POSITION_TEX;
		try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(8 * 4 * format.getVertexSize())) {
			BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, format);
			for (int k = 0; k < 8; k++) {
				int l = k % 4;
				int i1 = k / 4 % 2;
				float f13 = (float) (l) / 4.0F;
				float f14 = (float) (i1) / 2.0F;
				float f15 = (float) (l + 1) / 4.0F;
				float f16 = (float) (i1 + 1) / 2.0F;
				bufferBuilder.addVertex(-1.0F, 0.0F, -1.0F).setUv(f15, f16);
				bufferBuilder.addVertex(1.0F, 0.0F, -1.0F).setUv(f13, f16);
				bufferBuilder.addVertex(1.0F, 0.0F, 1.0F).setUv(f13, f14);
				bufferBuilder.addVertex(-1.0F, 0.0F, 1.0F).setUv(f15, f14);
			}
			try (MeshData mesh = bufferBuilder.buildOrThrow()) {
				return RenderSystem.getDevice().createBuffer(() -> "wellspring Moon", 32, mesh.vertexBuffer());
			}
		}
	}

	private static GpuBuffer buildSkyboxBuffer() {
		VertexFormat format = DefaultVertexFormat.POSITION_TEX_COLOR;
		try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(24 * format.getVertexSize())) {
			BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, format);
			float distance = 100.0F;
			float size = 100.0F;
			int color = 0xFFFFFFFF;
			addSkyboxFace(bufferBuilder, -size, distance, -size, 1.0F / 4.0F, 1.0F / 3.0F, size, distance, -size, 2.0F / 4.0F, 1.0F / 3.0F, size, distance, size, 2.0F / 4.0F, 0.0F, -size, distance, size, 1.0F / 4.0F, 0.0F, color);
			addSkyboxFace(bufferBuilder, -size, -distance, -size, 1.0F / 4.0F, 2.0F / 3.0F, -size, -distance, size, 1.0F / 4.0F, 3.0F / 3.0F, size, -distance, size, 2.0F / 4.0F, 3.0F / 3.0F, size, -distance, -size, 2.0F / 4.0F, 2.0F / 3.0F, color);
			addSkyboxFace(bufferBuilder, -distance, -size, size, 0.0F, 2.0F / 3.0F, -distance, -size, -size, 1.0F / 4.0F, 2.0F / 3.0F, -distance, size, -size, 1.0F / 4.0F, 1.0F / 3.0F, -distance, size, size, 0.0F, 1.0F / 3.0F, color);
			addSkyboxFace(bufferBuilder, -size, -size, -distance, 1.0F / 4.0F, 2.0F / 3.0F, size, -size, -distance, 2.0F / 4.0F, 2.0F / 3.0F, size, size, -distance, 2.0F / 4.0F, 1.0F / 3.0F, -size, size, -distance, 1.0F / 4.0F, 1.0F / 3.0F, color);
			addSkyboxFace(bufferBuilder, distance, -size, -size, 2.0F / 4.0F, 2.0F / 3.0F, distance, -size, size, 3.0F / 4.0F, 2.0F / 3.0F, distance, size, size, 3.0F / 4.0F, 1.0F / 3.0F, distance, size, -size, 2.0F / 4.0F, 1.0F / 3.0F, color);
			addSkyboxFace(bufferBuilder, size, -size, distance, 3.0F / 4.0F, 2.0F / 3.0F, -size, -size, distance, 4.0F / 4.0F, 2.0F / 3.0F, -size, size, distance, 4.0F / 4.0F, 1.0F / 3.0F, size, size, distance, 3.0F / 4.0F, 1.0F / 3.0F, color);
			try (MeshData meshData = bufferBuilder.buildOrThrow()) {
				return RenderSystem.getDevice().createBuffer(() -> "wellspring Skybox", 40, meshData.vertexBuffer());
			}
		}
	}

	private static GpuBuffer buildProceduralSkyBuffer() {
		VertexFormat format = DefaultVertexFormat.POSITION;
		try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(24 * format.getVertexSize())) {
			BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, format);
			float distance = 100.0F;
			float size = 100.0F;
			addProceduralSkyFace(bufferBuilder, -size, distance, -size, size, distance, -size, size, distance, size, -size, distance, size);
			addProceduralSkyFace(bufferBuilder, -size, -distance, -size, -size, -distance, size, size, -distance, size, size, -distance, -size);
			addProceduralSkyFace(bufferBuilder, -distance, -size, size, -distance, -size, -size, -distance, size, -size, -distance, size, size);
			addProceduralSkyFace(bufferBuilder, -size, -size, -distance, size, -size, -distance, size, size, -distance, -size, size, -distance);
			addProceduralSkyFace(bufferBuilder, distance, -size, -size, distance, -size, size, distance, size, size, distance, size, -size);
			addProceduralSkyFace(bufferBuilder, size, -size, distance, -size, -size, distance, -size, size, distance, size, size, distance);
			try (MeshData meshData = bufferBuilder.buildOrThrow()) {
				return RenderSystem.getDevice().createBuffer(() -> "wellspring Procedural Sky Geometry", 32, meshData.vertexBuffer());
			}
		}
	}

	private static void addSkyboxFace(BufferBuilder bufferBuilder, float x1, float y1, float z1, float u1, float v1, float x2, float y2, float z2, float u2, float v2, float x3, float y3, float z3, float u3, float v3, float x4, float y4, float z4,
			float u4, float v4, int color) {
		bufferBuilder.addVertex(x1, y1, z1).setUv(u1, v1).setColor(color);
		bufferBuilder.addVertex(x2, y2, z2).setUv(u2, v2).setColor(color);
		bufferBuilder.addVertex(x3, y3, z3).setUv(u3, v3).setColor(color);
		bufferBuilder.addVertex(x4, y4, z4).setUv(u4, v4).setColor(color);
	}

	private static void addProceduralSkyFace(BufferBuilder bufferBuilder,
			float x1, float y1, float z1,
			float x2, float y2, float z2,
			float x3, float y3, float z3,
			float x4, float y4, float z4) {
		bufferBuilder.addVertex(x1, y1, z1);
		bufferBuilder.addVertex(x2, y2, z2);
		bufferBuilder.addVertex(x3, y3, z3);
		bufferBuilder.addVertex(x4, y4, z4);
	}
}
