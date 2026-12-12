package net.irisshaders.iris.compat.sodium.mixin.clouds;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import me.jellysquid.mods.sodium.client.render.immediate.CloudRenderer;
import net.caffeinemc.mods.sodium.api.vertex.format.VertexFormatDescription;
import net.caffeinemc.mods.sodium.api.vertex.format.common.ColorVertex;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.compat.sodium.impl.vertex_format.entity_xhfp.CloudVertex;
import net.irisshaders.iris.pipeline.ShaderRenderingPipeline;
import net.irisshaders.iris.pipeline.WorldRenderingPipeline;
import net.irisshaders.iris.pipeline.programs.ShaderKey;
import net.irisshaders.iris.vertices.IrisVertexFormats;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30C;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CloudRenderer.class)
public abstract class MixinCloudRenderer {
	@Shadow
	private ShaderProgram shader;
	@Shadow
	@Final
	private BackgroundRenderer.FogData fogData;
	@Unique
	private VertexBuffer vertexBufferWithNormals;
	@Unique
	private int prevCenterCellXIris, prevCenterCellYIris, cachedRenderDistanceIris;

	@Inject(method = "writeVertex", at = @At("HEAD"), cancellable = true, remap = false)
	private static void writeIrisVertex(long buffer, float x, float y, float z, int color, CallbackInfoReturnable<Long> cir) {
		if (IrisApi.getInstance().isShaderPackInUse()) {
			CloudVertex.write(buffer, x, y, z, color);
			cir.setReturnValue(buffer + 20L);
		}
	}

	@Shadow
	protected abstract void rebuildGeometry(BufferBuilder bufferBuilder, int cloudDistance, int centerCellX, int centerCellZ);

	@Shadow
	protected abstract void applyFogModifiers(ClientWorld world, BackgroundRenderer.FogData fogData, ClientPlayerEntity player, int cloudDistance, float tickDelta);

	@Shadow
	private CloudRenderMode cloudRenderMode;

	@Inject(method = "render", at = @At(value = "HEAD"), cancellable = true)
	private void buildIrisVertexBuffer(ClientWorld level, ClientPlayerEntity player, MatrixStack matrices, Matrix4f projectionMatrix, float ticks, float tickDelta, double cameraX, double cameraY, double cameraZ, CallbackInfo ci) {
		if (IrisApi.getInstance().isShaderPackInUse()) {
			ci.cancel();
			renderIris(level, player, matrices, projectionMatrix, ticks, tickDelta, cameraX, cameraY, cameraZ);
		}
	}

	public void renderIris(@Nullable ClientWorld level, ClientPlayerEntity player, MatrixStack matrices, Matrix4f projectionMatrix, float ticks, float tickDelta, double cameraX, double cameraY, double cameraZ) {
		if (level == null) {
			return;
		}

		float cloudHeight = level.getDimensionEffects().getCloudsHeight();

		// Vanilla uses NaN height as a way to disable cloud rendering
		if (Float.isNaN(cloudHeight)) {
			return;
		}

		Vec3d color = level.getCloudsColor(tickDelta);

		double cloudTime = (ticks + tickDelta) * 0.03F;
		double cloudCenterX = (cameraX + cloudTime);
		double cloudCenterZ = (cameraZ) + 0.33D;

		int renderDistance = MinecraftClient.getInstance().options.getClampedViewDistance();
		int cloudDistance = Math.max(32, (renderDistance * 2) + 9);

		int centerCellX = (int) (Math.floor(cloudCenterX / 12));
		int centerCellZ = (int) (Math.floor(cloudCenterZ / 12));

		if (this.vertexBufferWithNormals == null || this.prevCenterCellXIris != centerCellX || this.prevCenterCellYIris != centerCellZ || this.cachedRenderDistanceIris != renderDistance || cloudRenderMode != MinecraftClient.getInstance().options.getCloudRenderModeValue()) {
			BufferBuilder bufferBuilder = Tessellator.getInstance().getBuffer();
			bufferBuilder.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

			this.cloudRenderMode = MinecraftClient.getInstance().options.getCloudRenderModeValue();

			this.rebuildGeometry(bufferBuilder, cloudDistance, centerCellX, centerCellZ);

			if (this.vertexBufferWithNormals == null) {
				this.vertexBufferWithNormals = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
			}

			this.vertexBufferWithNormals.bind();
			this.vertexBufferWithNormals.upload(bufferBuilder.end());

			VertexBuffer.unbind();

			this.prevCenterCellXIris = centerCellX;
			this.prevCenterCellYIris = centerCellZ;
			this.cachedRenderDistanceIris = renderDistance;
		}

		float previousEnd = RenderSystem.getShaderFogEnd();
		float previousStart = RenderSystem.getShaderFogStart();
		this.fogData.fogEnd = cloudDistance * 8;
		this.fogData.fogStart = (cloudDistance * 8) - 16;

		applyFogModifiers(level, this.fogData, player, cloudDistance * 8, tickDelta);


		RenderSystem.setShaderFogEnd(this.fogData.fogEnd);
		RenderSystem.setShaderFogStart(this.fogData.fogStart);

		float translateX = (float) (cloudCenterX - (centerCellX * 12));
		float translateZ = (float) (cloudCenterZ - (centerCellZ * 12));

		RenderSystem.enableDepthTest();

		this.vertexBufferWithNormals.bind();

		boolean insideClouds = cameraY < cloudHeight + 4.5f && cameraY > cloudHeight - 0.5f;
		boolean fastClouds = cloudRenderMode == CloudRenderMode.FAST;

		if (insideClouds || fastClouds) {
			RenderSystem.disableCull();
		} else {
			RenderSystem.enableCull();
		}

		if (MinecraftClient.isFabulousGraphicsOrBetter()) {
			MinecraftClient.getInstance().worldRenderer.getCloudsFramebuffer().beginWrite(false);
		}

		RenderSystem.setShaderColor((float) color.x, (float) color.y, (float) color.z, 0.8f);

		matrices.push();

		Matrix4f modelViewMatrix = matrices.peek().getPositionMatrix();
		modelViewMatrix.translate(-translateX, cloudHeight - (float) cameraY + 0.33F, -translateZ);

		// PASS 1: Set up depth buffer
		RenderSystem.disableBlend();
		RenderSystem.depthMask(true);
		RenderSystem.colorMask(false, false, false, false);

		this.vertexBufferWithNormals.draw(modelViewMatrix, projectionMatrix, this.getClouds());

		// PASS 2: Render geometry
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SrcFactor.ONE, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA);
		RenderSystem.depthMask(false);
		RenderSystem.enableDepthTest();
		RenderSystem.depthFunc(GL30C.GL_EQUAL);
		RenderSystem.colorMask(true, true, true, true);

		this.vertexBufferWithNormals.draw(modelViewMatrix, projectionMatrix, this.getClouds());

		matrices.pop();

		VertexBuffer.unbind();

		RenderSystem.disableBlend();
		RenderSystem.depthFunc(GL30C.GL_LEQUAL);

		RenderSystem.enableCull();
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

		if (MinecraftClient.isFabulousGraphicsOrBetter()) {
			MinecraftClient.getInstance().getFramebuffer().beginWrite(false);
		}

		RenderSystem.setShaderFogEnd(previousEnd);
		RenderSystem.setShaderFogStart(previousStart);
	}

	@ModifyArg(method = "rebuildGeometry", at = @At(value = "INVOKE", target = "Lorg/lwjgl/system/MemoryStack;nmalloc(I)J"))
	private int allocateNewSize(int size) {
		return IrisApi.getInstance().isShaderPackInUse() ? 480 : size;
	}

	@ModifyArg(method = "rebuildGeometry", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/api/vertex/buffer/VertexBufferWriter;push(Lorg/lwjgl/system/MemoryStack;JILnet/caffeinemc/mods/sodium/api/vertex/format/VertexFormatDescription;)V"), index = 3)
	private VertexFormatDescription modifyArgIris(VertexFormatDescription vertexFormatDescription) {
		if (IrisApi.getInstance().isShaderPackInUse()) {
			return CloudVertex.FORMAT;
		} else {
			return ColorVertex.FORMAT;
		}
	}

	private ShaderProgram getClouds() {
		WorldRenderingPipeline pipeline = Iris.getPipelineManager().getPipelineNullable();

		if (pipeline instanceof ShaderRenderingPipeline) {
			return ((ShaderRenderingPipeline) pipeline).getShaderMap().getShader(ShaderKey.CLOUDS_SODIUM);
		}

		return shader;
	}
}
