package net.irisshaders.iris.mixin;

import net.irisshaders.iris.pipeline.programs.ExtendedShader;
import net.minecraft.client.gl.GlProgramManager;
import net.minecraft.client.gl.ShaderProgramSetupView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GlProgramManager.class)
public class MixinProgramManager {
	@Inject(method = "deleteProgram", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;assertOnRenderThread()V"))
	private static void iris$releaseGeometry(ShaderProgramSetupView shader, CallbackInfo ci) {
		if (shader instanceof ExtendedShader && ((ExtendedShader) shader).getGeometry() != null) {
			((ExtendedShader) shader).getGeometry().release();
		}
		if (shader instanceof ExtendedShader && ((ExtendedShader) shader).getTessControl() != null) {
			((ExtendedShader) shader).getTessControl().release();
		}
		if (shader instanceof ExtendedShader && ((ExtendedShader) shader).getTessEval() != null) {
			((ExtendedShader) shader).getTessEval().release();
		}
	}
}
