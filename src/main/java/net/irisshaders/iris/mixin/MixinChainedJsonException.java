package net.irisshaders.iris.mixin;

import net.irisshaders.iris.gl.shader.ShaderCompileException;
import net.irisshaders.iris.helpers.FakeChainedJsonException;
import net.minecraft.util.InvalidHierarchicalFileException;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InvalidHierarchicalFileException.class)
public class MixinChainedJsonException {
	@Inject(method = "wrap", at = @At("HEAD"), cancellable = true)
	private static void iris$changeShaderParseException(Exception exception, CallbackInfoReturnable<InvalidHierarchicalFileException> cir) {
		if (exception instanceof ShaderCompileException e) {
			cir.setReturnValue(new FakeChainedJsonException(e));
		}
	}
}
