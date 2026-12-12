package net.irisshaders.iris.mixin.entity_render_context;

import net.irisshaders.iris.shaderpack.materialmap.NamespacedId;
import net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings;
import net.irisshaders.iris.uniforms.CapturedRenderingState;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EnderDragonEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(EnderDragonEntityRenderer.class)
public class MixinEnderDragonRenderer {
	private static final NamespacedId END_BEAM = new NamespacedId("minecraft", "end_crystal_beam");
	private static int previousE;

	@Inject(method = "renderCrystalBeam", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;push()V"))
	private static void changeId(float f, float g, float h, float i, int j, MatrixStack poseStack, VertexConsumerProvider multiBufferSource, int k, CallbackInfo ci) {
		if (WorldRenderingSettings.INSTANCE.getEntityIds() == null) return;

		previousE = CapturedRenderingState.INSTANCE.getCurrentRenderedEntity();
		CapturedRenderingState.INSTANCE.setCurrentEntity(WorldRenderingSettings.INSTANCE.getEntityIds().applyAsInt(END_BEAM));
	}

	@Inject(method = "renderCrystalBeam", at = @At(value = "RETURN"))
	private static void changeId2(CallbackInfo ci) {
		if (previousE != 0) {
			CapturedRenderingState.INSTANCE.setCurrentEntity(previousE);
			previousE = 0;
		}
	}
}
