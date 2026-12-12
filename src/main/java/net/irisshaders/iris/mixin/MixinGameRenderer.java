package net.irisshaders.iris.mixin;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlDebugInfo;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.gl.program.IrisProgramTypes;
import net.irisshaders.iris.pathways.HandRenderer;
import net.irisshaders.iris.pipeline.ShaderRenderingPipeline;
import net.irisshaders.iris.pipeline.WorldRenderingPhase;
import net.irisshaders.iris.pipeline.WorldRenderingPipeline;
import net.irisshaders.iris.pipeline.programs.ShaderKey;
import net.irisshaders.iris.shadows.ShadowRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderStage;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.BufferBuilderStorage;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.resource.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;

@Mixin(GameRenderer.class)
public class MixinGameRenderer {
	@Shadow
	private boolean renderHand;

	@Inject(method = "getPositionProgram", at = @At("HEAD"), cancellable = true)
	private static void iris$overridePositionShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (isSky()) {
			override(ShaderKey.SKY_BASIC, cir);
		} else if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_BASIC, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.BASIC, cir);
		}
	}

	@Inject(method = "getPositionColorProgram", at = @At("HEAD"), cancellable = true)
	private static void iris$overridePositionColorShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (isSky()) {
			override(ShaderKey.SKY_BASIC_COLOR, cir);
		} else if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_BASIC_COLOR, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.BASIC_COLOR, cir);
		}
	}

	@Inject(method = "getPositionTexProgram", at = @At("HEAD"), cancellable = true)
	private static void iris$overridePositionTexShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (isSky()) {
			override(ShaderKey.SKY_TEXTURED, cir);
		} else if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_TEX, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.TEXTURED, cir);
		}
	}

	@Inject(method = "getPositionTexColorProgram", at = @At("HEAD"), cancellable = true)
	private static void iris$overridePositionTexColorShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (isSky()) {
			override(ShaderKey.SKY_TEXTURED_COLOR, cir);
		} else if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_TEX_COLOR, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.TEXTURED_COLOR, cir);
		}
	}

	//TODO: check cloud phase

	@Inject(method = {
		"getParticleProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideParticleShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (isPhase(WorldRenderingPhase.RAIN_SNOW)) {
			override(ShaderKey.WEATHER, cir);
		} else if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_PARTICLES, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.PARTICLES, cir);
		}
	}

	@Inject(method = "getPositionTexColorNormalProgram", at = @At("HEAD"), cancellable = true)
	private static void iris$overridePositionTexColorNormalShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_CLOUDS, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.CLOUDS, cir);
		}
	}

	@Inject(method = "getRenderTypeSolidProgram", at = @At("HEAD"), cancellable = true)
	private static void iris$overrideSolidShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			// TODO: Wrong program
			override(ShaderKey.SHADOW_TERRAIN_CUTOUT, cir);
		} else if (isBlockEntities() || isEntities()) {
			override(ShaderKey.MOVING_BLOCK, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.TERRAIN_SOLID, cir);
		}
	}

	@Inject(method = {
		"getRenderTypeCutoutProgram",
		"getRenderTypeCutoutMippedProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideCutoutShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_TERRAIN_CUTOUT, cir);
		} else if (isBlockEntities() || isEntities()) {
			override(ShaderKey.MOVING_BLOCK, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.TERRAIN_CUTOUT, cir);
		}
	}

	@Inject(method = {
		"getRenderTypeTranslucentProgram",
		"getRenderTypeTranslucentProgram",
		"getRenderTypeTranslucentMovingBlockProgram",
		"getRenderTypeTripwireProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideTranslucentShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_TERRAIN_CUTOUT, cir);
		} else if (isBlockEntities() || isEntities()) {
			override(ShaderKey.MOVING_BLOCK, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.TERRAIN_TRANSLUCENT, cir);
		}
	}

	// TODO: getPositionColorLightmapShader

	@Inject(method = {
		"getRenderTypeEntityCutoutProgram",
		"getRenderTypeEntityCutoutNoNullProgram",
		"getRenderTypeEntityCutoutNoNullZOffsetProgram",
		"getRenderTypeEntityDecalProgram",
		"getRenderTypeEntitySmoothCutoutProgram",
		"getRenderTypeArmorCutoutNoCullProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideEntityCutoutShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_ENTITIES_CUTOUT, cir);
		} else if (HandRenderer.INSTANCE.isActive()) {
			override(HandRenderer.INSTANCE.isRenderingSolid() ? ShaderKey.HAND_CUTOUT_DIFFUSE : ShaderKey.HAND_WATER_DIFFUSE, cir);
		} else if (isBlockEntities()) {
			override(ShaderKey.BLOCK_ENTITY_DIFFUSE, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.ENTITIES_CUTOUT_DIFFUSE, cir);
		}
	}

	// TODO: getPositionTexLightmapColorShader

	@Inject(method = {
		"getRenderTypeEntityTranslucentProgram",
		"getRenderTypeEntityTranslucentCullProgram",
		"getRenderTypeItemEntityTranslucentCullProgram",
		"getRenderTypeBreezeWindProgram",
		"getRenderTypeEntityNoOutlineProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideEntityTranslucentShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_ENTITIES_CUTOUT, cir);
		} else if (HandRenderer.INSTANCE.isActive()) {
			override(HandRenderer.INSTANCE.isRenderingSolid() ? ShaderKey.HAND_CUTOUT_DIFFUSE : ShaderKey.HAND_WATER_DIFFUSE, cir);
		} else if (isBlockEntities()) {
			override(ShaderKey.BE_TRANSLUCENT, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.ENTITIES_TRANSLUCENT, cir);
		}
	}

	@Inject(method = {
		"getRenderTypeEnergySwirlProgram",
		"getRenderTypeEntityShadowProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideEnergySwirlShadowShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_ENTITIES_CUTOUT, cir);
		} else if (HandRenderer.INSTANCE.isActive()) {
			override(HandRenderer.INSTANCE.isRenderingSolid() ? ShaderKey.HAND_CUTOUT : ShaderKey.HAND_TRANSLUCENT, cir);
		} else if (isBlockEntities()) {
			override(ShaderKey.BLOCK_ENTITY, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.ENTITIES_CUTOUT, cir);
		}
	}

	@Inject(method = {
		"getRenderTypeGlintProgram",
		"getRenderTypeGlintDirectProgram",
		"getRenderTypeGlintTranslucentProgram",
		"getRenderTypeArmorGlintProgram",
		"getRenderTypeEntityGlintDirectProgram",
		"getRenderTypeEntityGlintProgram",
		"getRenderTypeArmorEntityGlintProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideGlintShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (shouldOverrideShaders()) {
			override(ShaderKey.GLINT, cir);
		}
	}

	@Inject(method = {
		"getRenderTypeEntitySolidProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideEntitySolidDiffuseShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_ENTITIES_CUTOUT, cir);
		} else if (HandRenderer.INSTANCE.isActive()) {
			override(HandRenderer.INSTANCE.isRenderingSolid() ? ShaderKey.HAND_CUTOUT_DIFFUSE : ShaderKey.HAND_WATER_DIFFUSE, cir);
		} else if (isBlockEntities()) {
			override(ShaderKey.BLOCK_ENTITY_DIFFUSE, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.ENTITIES_SOLID_DIFFUSE, cir);
		}
	}

	@Inject(method = {
		"getRenderTypeWaterMaskProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideEntitySolidShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_ENTITIES_CUTOUT, cir);
		} else if (HandRenderer.INSTANCE.isActive()) {
			override(HandRenderer.INSTANCE.isRenderingSolid() ? ShaderKey.HAND_CUTOUT : ShaderKey.HAND_TRANSLUCENT, cir);
		} else if (isBlockEntities()) {
			override(ShaderKey.BLOCK_ENTITY, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.ENTITIES_SOLID, cir);
		}
	}

	@Inject(method = "getRenderTypeBeaconBeamProgram", at = @At("HEAD"), cancellable = true)
	private static void iris$overrideBeaconBeamShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_BEACON_BEAM, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.BEACON, cir);
		}
	}

	@Inject(method = "getRenderTypeEntityAlphaProgram", at = @At("HEAD"), cancellable = true)
	private static void iris$overrideEntityAlphaShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (!ShadowRenderer.ACTIVE) {
			override(ShaderKey.ENTITIES_ALPHA, cir);
		}
	}

	@Inject(method = {
		"getRenderTypeEyesProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideEntityEyesShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_ENTITIES_CUTOUT, cir);
		} else if (isBlockEntities()) {
			override(ShaderKey.BLOCK_ENTITY, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.ENTITIES_EYES, cir);
		}
	}

	@Inject(method = {
		"getRenderTypeEntityTranslucentEmissiveProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideEntityTranslucentEmissiveShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			// TODO: Wrong program
			override(ShaderKey.SHADOW_ENTITIES_CUTOUT, cir);
		} else if (isBlockEntities()) {
			override(ShaderKey.BLOCK_ENTITY, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.ENTITIES_EYES_TRANS, cir);
		}
	}

	@Inject(method = {
		"getRenderTypeLeashProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideLeashShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_LEASH, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.LEASH, cir);
		}
	}

	@Inject(method = {
		"getRenderTypeLightningProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideLightningShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_LIGHTNING, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.LIGHTNING, cir);
		}
	}
	// NOTE: getRenderTypeOutlineShader should not be overriden.

	@Inject(method = {
		"getRenderTypeCrumblingProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideCrumblingShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (shouldOverrideShaders() && !ShadowRenderer.ACTIVE) {
			override(ShaderKey.CRUMBLING, cir);
		}
	}

	@Inject(method = {
		"getRenderTypeTextProgram",
		"getRenderTypeTextSeeThroughProgram",
		"getPositionColorTexLightmapProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideTextShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_TEXT, cir);
		} else if (HandRenderer.INSTANCE.isActive()) {
			override(ShaderKey.HAND_TEXT, cir);
		} else if (isBlockEntities()) {
			override(ShaderKey.TEXT_BE, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.TEXT, cir);
		}
	}

	@Inject(method = {
		"getRenderTypeTextBackgroundProgram",
		"getRenderTypeTextBackgroundSeeThroughProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideTextBackgroundShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_TEXT_BG, cir);
		} else {
			override(ShaderKey.TEXT_BG, cir);
		}
	}

	@Inject(method = {
		"getRenderTypeTextIntensityProgram",
		"getRenderTypeTextIntensitySeeThroughProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideTextIntensityShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_TEXT_INTENSITY, cir);
		} else if (HandRenderer.INSTANCE.isActive()) {
			override(ShaderKey.HAND_TEXT_INTENSITY, cir);
		} else if (isBlockEntities()) {
			override(ShaderKey.TEXT_INTENSITY_BE, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.TEXT_INTENSITY, cir);
		}
	}

	@Inject(method = {
		"getRenderTypeLinesProgram"
	}, at = @At("HEAD"), cancellable = true)
	private static void iris$overrideLinesShader(CallbackInfoReturnable<ShaderProgram> cir) {
		if (ShadowRenderer.ACTIVE) {
			override(ShaderKey.SHADOW_LINES, cir);
		} else if (shouldOverrideShaders()) {
			override(ShaderKey.LINES, cir);
		}
	}

	private static boolean isBlockEntities() {
		WorldRenderingPipeline pipeline = Iris.getPipelineManager().getPipelineNullable();

		return pipeline != null && pipeline.getPhase() == WorldRenderingPhase.BLOCK_ENTITIES;
	}

	private static boolean isEntities() {
		WorldRenderingPipeline pipeline = Iris.getPipelineManager().getPipelineNullable();

		return pipeline != null && pipeline.getPhase() == WorldRenderingPhase.ENTITIES;
	}

	private static boolean isSky() {
		WorldRenderingPipeline pipeline = Iris.getPipelineManager().getPipelineNullable();

		if (pipeline != null) {
			return switch (pipeline.getPhase()) {
				case CUSTOM_SKY, SKY, SUNSET, SUN, STARS, VOID, MOON -> true;
				default -> false;
			};
		} else {
			return false;
		}
	}

	// ignored: getRenderTypeEndGatewayProgram (we replace the end portal rendering for shaders)
	// ignored: getRenderTypeEndPortalProgram (we replace the end portal rendering for shaders)

	private static boolean isPhase(WorldRenderingPhase phase) {
		WorldRenderingPipeline pipeline = Iris.getPipelineManager().getPipelineNullable();

		if (pipeline != null) {
			return pipeline.getPhase() == phase;
		} else {
			return false;
		}
	}

	private static boolean shouldOverrideShaders() {
		WorldRenderingPipeline pipeline = Iris.getPipelineManager().getPipelineNullable();

		if (pipeline instanceof ShaderRenderingPipeline) {
			return ((ShaderRenderingPipeline) pipeline).shouldOverrideShaders();
		} else {
			return false;
		}
	}

	private static void override(ShaderKey key, CallbackInfoReturnable<ShaderProgram> cir) {
		WorldRenderingPipeline pipeline = Iris.getPipelineManager().getPipelineNullable();

		if (pipeline instanceof ShaderRenderingPipeline) {
			ShaderProgram override = ((ShaderRenderingPipeline) pipeline).getShaderMap().getShader(key);

			if (override != null) {
				cir.setReturnValue(override);
			}
		}
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void iris$logSystem(MinecraftClient arg, HeldItemRenderer arg2, ResourceManager arg3, BufferBuilderStorage arg4, CallbackInfo ci) {
		Iris.logger.info("Hardware information:");
		Iris.logger.info("CPU: " + GlDebugInfo.getCpuInfo());
		Iris.logger.info("GPU: " + GlDebugInfo.getRenderer() + " (Supports OpenGL " + GlDebugInfo.getVersion() + ")");
		Iris.logger.info("OS: " + System.getProperty("os.name") + " (" + System.getProperty("os.version") + ")");
	}

	@Redirect(method = "renderHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"))
	private void iris$disableVanillaHandRendering(HeldItemRenderer itemInHandRenderer, float tickDelta, MatrixStack poseStack, Immediate bufferSource, ClientPlayerEntity localPlayer, int light) {
		if (IrisApi.getInstance().isShaderPackInUse()) {
			return;
		}

		itemInHandRenderer.renderItem(tickDelta, poseStack, bufferSource, localPlayer, light);
	}

	@Inject(method = "renderWorld", at = @At("TAIL"))
	private void iris$runColorSpace(float pGameRenderer0, long pLong1, MatrixStack pPoseStack2, CallbackInfo ci) {
		Iris.getPipelineManager().getPipeline().ifPresent(WorldRenderingPipeline::finalizeGameRendering);
	}

	@Redirect(method = "loadPrograms", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Lists;newArrayList()Ljava/util/ArrayList;"))
	private ArrayList<ShaderStage> iris$reloadGeometryShaders() {
		ArrayList<ShaderStage> programs = Lists.newArrayList();
		programs.addAll(IrisProgramTypes.GEOMETRY.getLoadedShaders().values());
		programs.addAll(IrisProgramTypes.TESS_CONTROL.getLoadedShaders().values());
		programs.addAll(IrisProgramTypes.TESS_EVAL.getLoadedShaders().values());
		return programs;
	}
}
