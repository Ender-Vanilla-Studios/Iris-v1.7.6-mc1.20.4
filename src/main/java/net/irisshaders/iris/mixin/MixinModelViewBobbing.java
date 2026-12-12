package net.irisshaders.iris.mixin;

import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * This mixin makes the effects of view bobbing and nausea apply to the model view matrix, not the projection matrix.
 * <p>
 * Applying these effects to the projection matrix causes severe issues with most shaderpacks. As it turns out, OptiFine
 * applies these effects to the modelview matrix. As such, we must do the same to properly run shaderpacks.
 * <p>
 * This mixin makes use of the matrix stack in order to make these changes without more invasive changes.
 */
@Mixin(GameRenderer.class)
public class MixinModelViewBobbing {
	@Unique
	private Matrix4f bobbingEffectsModel;

	@Unique
	private boolean areShadersOn;

	@Inject(method = "renderWorld", at = @At("HEAD"))
	private void iris$saveShadersOn(float pGameRenderer0, long pLong1, MatrixStack pPoseStack2, CallbackInfo ci) {
		areShadersOn = IrisApi.getInstance().isShaderPackInUse();
	}

	@ModifyArg(method = "renderWorld", index = 0,
		at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/render/GameRenderer;tiltViewWhenHurt(Lnet/minecraft/client/util/math/MatrixStack;F)V"))
	private MatrixStack iris$separateViewBobbing(MatrixStack stack) {
		if (!areShadersOn) return stack;

		stack.push();
		stack.peek().getPositionMatrix().identity();

		return stack;
	}

	@Redirect(method = "renderWorld",
		at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/util/math/MatrixStack;peek()Lnet/minecraft/client/util/math/MatrixStack$Entry;"),
		slice = @Slice(from = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/render/GameRenderer;tiltViewWhenHurt(Lnet/minecraft/client/util/math/MatrixStack;F)V"), to = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/GameRenderer;loadProjectionMatrix(Lorg/joml/Matrix4f;)V")))
	private MatrixStack.Entry iris$saveBobbing(MatrixStack stack) {
		if (!areShadersOn) return stack.peek();

		bobbingEffectsModel = new Matrix4f(stack.peek().getPositionMatrix());

		stack.pop();

		return stack.peek();
	}

	@Inject(method = "renderWorld",
		at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/render/GameRenderer;loadProjectionMatrix(Lorg/joml/Matrix4f;)V"))
	private void iris$applyBobbingToModelView(float tickDelta, long limitTime, MatrixStack matrix, CallbackInfo ci) {
		if (!areShadersOn) return;

		matrix.peek().getPositionMatrix().mul(bobbingEffectsModel);

		bobbingEffectsModel = null;
	}
}
