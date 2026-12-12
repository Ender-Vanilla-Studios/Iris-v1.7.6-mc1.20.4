package net.irisshaders.iris.mixin;

import it.unimi.dsi.fastutil.objects.Object2IntFunction;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.pipeline.WorldRenderingPipeline;
import net.irisshaders.iris.shaderpack.materialmap.NamespacedId;
import net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings;
import net.irisshaders.iris.uniforms.CapturedRenderingState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldView;
import net.minecraft.world.chunk.Chunk;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public class MixinEntityRenderDispatcher {
	private static final String RENDER_SHADOW =
		"renderShadow(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/entity/Entity;FFLnet/minecraft/world/WorldView;F)V";
	private static final String RENDER_BLOCK_SHADOW =
		"Lnet/minecraft/client/render/entity/EntityRenderDispatcher;renderShadowPart(Lnet/minecraft/client/util/math/MatrixStack$Entry;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/world/chunk/Chunk;Lnet/minecraft/world/WorldView;Lnet/minecraft/util/math/BlockPos;DDDFF)V";

	@Unique
	private static final NamespacedId shadowId = new NamespacedId("minecraft", "entity_shadow");

	@Unique
	private static final NamespacedId flameId = new NamespacedId("minecraft", "entity_flame");

	@Unique
	private static int cachedId;

	@Inject(method = RENDER_SHADOW, at = @At("HEAD"), cancellable = true)
	private static void iris$maybeSuppressEntityShadow(MatrixStack poseStack, VertexConsumerProvider bufferSource,
													   Entity entity, float opacity, float tickDelta, WorldView level,
													   float radius, CallbackInfo ci) {
		if (!iris$maybeSuppressShadow(ci)) {
			Object2IntFunction<NamespacedId> entityIds = WorldRenderingSettings.INSTANCE.getEntityIds();

			if (entityIds == null) {
				return;
			}

			cachedId = CapturedRenderingState.INSTANCE.getCurrentRenderedEntity();
			CapturedRenderingState.INSTANCE.setCurrentEntity(entityIds.getInt(shadowId));
		}
	}

	@Inject(method = "renderShadow", at = @At("RETURN"))
	private static void restoreShadow(MatrixStack pPoseStack0, VertexConsumerProvider pMultiBufferSource1, Entity pEntity2, float pFloat3, float pFloat4, WorldView pLevelReader5, float pFloat6, CallbackInfo ci) {
		CapturedRenderingState.INSTANCE.setCurrentEntity(cachedId);
		cachedId = 0;
	}

	// The underlying method called by renderShadow.
	@Inject(method = "renderShadowPart", at = @At("HEAD"), cancellable = true)
	private static void renderBlockShadow(MatrixStack.Entry pPoseStack$Pose0, VertexConsumer pVertexConsumer1, Chunk pChunkAccess2, WorldView pLevelReader3, BlockPos pBlockPos4, double pDouble5, double pDouble6, double pDouble7, float pFloat8, float pFloat9, CallbackInfo ci) {
		iris$maybeSuppressShadow(ci);
	}

	// First Person Model by tr7zw compatibility, this is a method added by First Person Model:
	// https://github.com/tr7zw/FirstPersonModel/blob/172ab05368832df82e34ca9f9b06814672f69f59/FPShared/src/main/java/dev/tr7zw/firstperson/mixins/RenderDispatcherMixin.java#L68
	// The renderBlockShadow injection will handle this, but it's easier to suppress it before all of the other calculations.
	@SuppressWarnings("all")
	@Inject(method = "renderOffsetShadow", at = @At("HEAD"), cancellable = true, require = 0, remap = false, expect = 0)
	private static void iris$maybeSuppressEntityShadow(MatrixStack poseStack, VertexConsumerProvider bufferSource,
													   Entity entity, float opacity, float tickDelta, WorldView level,
													   float radius, Vec3d offset, CallbackInfo ci) {
		iris$maybeSuppressShadow(ci);
	}

	@Unique
	private static boolean iris$maybeSuppressShadow(CallbackInfo ci) {
		WorldRenderingPipeline pipeline = Iris.getPipelineManager().getPipelineNullable();

		if (pipeline != null && pipeline.shouldDisableVanillaEntityShadows()) {
			ci.cancel();
			return true;
		}

		return false;
	}

	@Inject(method = "renderFire", at = @At("HEAD"))
	private void iris$setFlameId(MatrixStack poseStack, VertexConsumerProvider multiBufferSource, Entity entity, Quaternionf quaternionf, CallbackInfo ci) {
		Object2IntFunction<NamespacedId> entityIds = WorldRenderingSettings.INSTANCE.getEntityIds();

		if (entityIds == null) {
			return;
		}

		cachedId = CapturedRenderingState.INSTANCE.getCurrentRenderedEntity();
		CapturedRenderingState.INSTANCE.setCurrentEntity(entityIds.getInt(flameId));
	}

	@Inject(method = "renderFire", at = @At("RETURN"))
	private void restoreFlameId(MatrixStack poseStack, VertexConsumerProvider multiBufferSource, Entity entity, Quaternionf quaternionf, CallbackInfo ci) {
		CapturedRenderingState.INSTANCE.setCurrentEntity(cachedId);
		cachedId = 0;
	}
}
