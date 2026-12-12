package net.irisshaders.iris.mixin.fantastic;

import net.irisshaders.iris.Iris;
import net.irisshaders.iris.fantastic.ParticleRenderingPhase;
import net.irisshaders.iris.fantastic.PhasedParticleEngine;
import net.irisshaders.iris.pipeline.WorldRenderingPipeline;
import net.irisshaders.iris.shaderpack.properties.ParticleRenderingSettings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.render.BufferBuilderStorage;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Uses the PhasedParticleManager changes to render opaque particles much earlier than other particles.
 * <p>
 * See the comments in {@link MixinParticleEngine} for more details.
 */
@Mixin(WorldRenderer.class)
public class MixinLevelRenderer {
	@Shadow
	@Final
	private MinecraftClient client;

	@Shadow
	private BufferBuilderStorage bufferBuilders;

	@Inject(method = "render", at = @At("HEAD"))
	private void iris$resetParticleManagerPhase(MatrixStack poseStack, float f, long l, boolean bl, Camera camera, GameRenderer gameRenderer, LightmapTextureManager lightTexture, Matrix4f projectionMatrix, CallbackInfo ci) {
		((PhasedParticleEngine) client.particleManager).setParticleRenderingPhase(ParticleRenderingPhase.EVERYTHING);
	}

	@Inject(method = "render", at = @At(value = "CONSTANT", args = "stringValue=entities"))
	private void iris$renderOpaqueParticles(MatrixStack poseStack, float f, long l, boolean bl, Camera camera, GameRenderer gameRenderer, LightmapTextureManager lightTexture, Matrix4f projectionMatrix, CallbackInfo ci) {
		client.getProfiler().swap("opaque_particles");

		VertexConsumerProvider.Immediate bufferSource = bufferBuilders.getEntityVertexConsumers();

		ParticleRenderingSettings settings = getRenderingSettings();

		if (settings == ParticleRenderingSettings.BEFORE) {
			client.particleManager.renderParticles(poseStack, bufferSource, lightTexture, camera, f);
		} else if (settings == ParticleRenderingSettings.MIXED) {
			((PhasedParticleEngine) client.particleManager).setParticleRenderingPhase(ParticleRenderingPhase.OPAQUE);
			client.particleManager.renderParticles(poseStack, bufferSource, lightTexture, camera, f);
		}
	}

	@Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/ParticleManager;renderParticles(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/render/LightmapTextureManager;Lnet/minecraft/client/render/Camera;F)V"))
	private void iris$renderTranslucentAfterDeferred(ParticleManager instance, MatrixStack poseStack, VertexConsumerProvider.Immediate bufferSource, LightmapTextureManager lightTexture, Camera camera, float f) {
		ParticleRenderingSettings settings = getRenderingSettings();

		if (settings == ParticleRenderingSettings.AFTER) {
			client.particleManager.renderParticles(poseStack, bufferSource, lightTexture, camera, f);
		} else if (settings == ParticleRenderingSettings.MIXED) {
			((PhasedParticleEngine) client.particleManager).setParticleRenderingPhase(ParticleRenderingPhase.TRANSLUCENT);
			client.particleManager.renderParticles(poseStack, bufferSource, lightTexture, camera, f);
		}
	}

	private ParticleRenderingSettings getRenderingSettings() {
		return Iris.getPipelineManager().getPipeline().map(WorldRenderingPipeline::getParticleRenderingSettings).orElse(ParticleRenderingSettings.MIXED);
	}
}
