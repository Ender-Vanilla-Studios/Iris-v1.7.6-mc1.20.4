package net.irisshaders.iris.mixin;

import net.minecraft.client.render.BufferBuilderStorage;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(WorldRenderer.class)
public interface LevelRendererAccessor {
	@Accessor("entityRenderDispatcher")
	EntityRenderDispatcher getEntityRenderDispatcher();

	@Invoker("renderLayer")
	void invokeRenderChunkLayer(RenderLayer terrainLayer, MatrixStack modelView, double cameraX, double cameraY, double cameraZ, Matrix4f projectionMatrix);

	@Invoker("setupTerrain")
	void invokeSetupRender(Camera camera, Frustum frustum, boolean hasForcedFrustum, boolean spectator);

	@Invoker("renderEntity")
	void invokeRenderEntity(Entity entity, double cameraX, double cameraY, double cameraZ, float tickDelta, MatrixStack poseStack, VertexConsumerProvider bufferSource);

	@Accessor("world")
	ClientWorld getLevel();

	@Accessor("bufferBuilders")
	BufferBuilderStorage getRenderBuffers();

	@Accessor("bufferBuilders")
	void setRenderBuffers(BufferBuilderStorage buffers);

	@Accessor("cloudsDirty")
	boolean shouldRegenerateClouds();

	@Accessor("cloudsDirty")
	void setShouldRegenerateClouds(boolean shouldRegenerate);
}
