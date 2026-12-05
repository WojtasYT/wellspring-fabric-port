package net.mcreator.wellspring.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.lang.reflect.Field;
import java.util.Optional;
import java.util.OptionalDouble;

public class WellspringModSkyboxRenderer {
private static final ResourceKey<Level> THESIFT_DIMENSION = ResourceKey.create(
Registries.DIMENSION, Identifier.parse("wellspring:thesift")
);

private static final RenderPipeline SKY_BOX_PIPELINE = RenderPipelines.CELESTIAL;

private static final Identifier SKY_STAGE_1 = Identifier.parse("wellspring:textures/environment/thesift_sky1.png");
private static final Identifier SKY_STAGE_2 = Identifier.parse("wellspring:textures/environment/thesift_sky2.png");
private static final Identifier SKY_STAGE_3 = Identifier.parse("wellspring:textures/environment/thesift_sky3.png");

private static final long PERIOD_TICKS = 12000L;
private static final long FADE_TICKS = 600L;

private static GpuBuffer skyBoxBuffer;
private static RenderSystem.AutoStorageIndexBuffer skyBoxIndexBuffer;
private static Field mainRenderTargetField;
private static boolean texturesPreloaded;

public static void init() {
ClientLifecycleEvents.CLIENT_STARTED.register(WellspringModSkyboxRenderer::preloadSkyTextures);

LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.register(context -> {
Minecraft mc = Minecraft.getInstance();
ClientLevel level = mc.level;
if (level == null || !level.dimension().equals(THESIFT_DIMENSION)) return;

if (!texturesPreloaded) {
preloadSkyTextures(mc);
}

long dayTime = level.getDefaultClockTime();
float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
float cycleTime = (float) (dayTime % PERIOD_TICKS) + partialTick;

int currentStage = (int) (Math.floorDiv(dayTime, PERIOD_TICKS) % 3L);
if (currentStage < 0) currentStage += 3;
int nextStage = (currentStage + 1) % 3;

float blend = 0.0F;
if (cycleTime >= PERIOD_TICKS - FADE_TICKS) {
blend = Mth.clamp((cycleTime - (PERIOD_TICKS - FADE_TICKS)) / (float) FADE_TICKS, 0.0F, 1.0F);
}

PoseStack poseStack = context.poseStack();
if (poseStack == null) poseStack = new PoseStack();
poseStack.pushPose();
float angle = (dayTime + partialTick) * 0.005F;
poseStack.rotate(Axis.YP.rotationDegrees(angle));

if (skyBoxBuffer == null) {
skyBoxBuffer = createSkyBoxBuffer();
skyBoxIndexBuffer = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
}

renderStageTexture(poseStack, getStageTexture(currentStage), 1.0F);
if (blend > 0.001F) {
renderStageTexture(poseStack, getStageTexture(nextStage), blend);
}
poseStack.popPose();
});
}

private static void preloadSkyTextures(Minecraft mc) {
if (mc == null) return;
TextureManager textureManager = mc.getTextureManager();
if (textureManager == null) return;
try {
textureManager.getTexture(SKY_STAGE_1);
textureManager.getTexture(SKY_STAGE_2);
textureManager.getTexture(SKY_STAGE_3);
texturesPreloaded = true;
} catch (Throwable ignored) {
}
}

private static RenderTarget getMainTarget() {
try {
Minecraft mc = Minecraft.getInstance();
if (mainRenderTargetField == null) {
for (Field f : Minecraft.class.getDeclaredFields()) {
if (RenderTarget.class.isAssignableFrom(f.getType())) {
f.setAccessible(true);
mainRenderTargetField = f;
break;
}
}
}
return mainRenderTargetField != null ? (RenderTarget) mainRenderTargetField.get(mc) : null;
} catch (Throwable t) {
return null;
}
}

private static Identifier getStageTexture(int stage) {
return switch (stage) {
case 1 -> SKY_STAGE_2;
case 2 -> SKY_STAGE_3;
default -> SKY_STAGE_1;
};
}

private static void renderStageTexture(PoseStack poseStack, Identifier textureLocation, float alpha) {
TextureManager textureManager = Minecraft.getInstance().getTextureManager();
AbstractTexture texture = textureManager.getTexture(textureLocation);
RenderTarget target = getMainTarget();
if (texture == null || target == null) return;

Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
modelViewStack.pushMatrix();
modelViewStack.mul(poseStack.last().pose());

GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(
RenderSystem.getModelViewMatrixCopy(),
new Vector4f(1.0F, 1.0F, 1.0F, alpha),
new Vector3f(),
new Matrix4f()
);

GpuBuffer indices = skyBoxIndexBuffer.getBuffer(36);
try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
() -> "thesift skybox",
target.getColorTextureView(),
Optional.empty(),
target.getDepthTextureView(),
OptionalDouble.empty()
)) {
renderPass.setPipeline(RenderSystem.getCompiledPipeline(SKY_BOX_PIPELINE));
RenderSystem.bindDefaultUniforms(renderPass);
renderPass.setUniform("DynamicTransforms", transforms);
renderPass.setUniform("Sampler0", texture.getTextureView(), texture.getSampler());
renderPass.setVertexBuffer(0, skyBoxBuffer.slice());
renderPass.setIndexBuffer(indices, skyBoxIndexBuffer.type());
renderPass.drawIndexed(0, 0, 36, 1, 0);
}
modelViewStack.popMatrix();
}

private static GpuBuffer createSkyBoxBuffer() {
try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize() * 24)) {
BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
for (int i = 0; i < 6; ++i) {
Matrix4f matrix4f = new Matrix4f();
switch (i) {
case 1 -> matrix4f.rotationX(Mth.HALF_PI);
case 2 -> matrix4f.rotationX(-Mth.HALF_PI);
case 3 -> matrix4f.rotationX(Mth.PI);
case 4 -> matrix4f.rotationZ(Mth.HALF_PI);
case 5 -> matrix4f.rotationZ(-Mth.HALF_PI);
}
float u0 = (i % 3) / 3.0F;
float u1 = (i % 3 + 1) / 3.0F;
float v0 = (i / 3) / 2.0F;
float v1 = (i / 3 + 1) / 2.0F;
putVertex(bufferBuilder, matrix4f, -100.0F, -100.0F, -100.0F, u0, v0);
putVertex(bufferBuilder, matrix4f, -100.0F, -100.0F, 100.0F, u0, v1);
putVertex(bufferBuilder, matrix4f, 100.0F, -100.0F, 100.0F, u1, v1);
putVertex(bufferBuilder, matrix4f, 100.0F, -100.0F, -100.0F, u1, v0);
}
try (MeshData meshData = bufferBuilder.buildOrThrow()) {
return RenderSystem.getDevice().createBuffer(() -> "Thesift SkyBox VertexBuffer", 40, meshData.vertexBuffer());
}
}
}

private static void putVertex(VertexConsumer buffer, Matrix4f matrix, float x, float y, float z, float u, float v) {
buffer.addVertex(matrix, x, y, z).setUv(u, v).setColor(ARGB.white(1.0F));
}
}