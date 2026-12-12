package net.irisshaders.iris.mixin.texture;

import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Identifier.class, priority = 1010)
public class MixinResourceLocation {
	@Inject(method = "isPathValid", at = @At("HEAD"), cancellable = true)
	private static void iris$blockDUMMY(String string, CallbackInfoReturnable<Boolean> cir) {
		if (string.equals("DUMMY")) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "isPathCharacterValid", at = @At("HEAD"), cancellable = true)
	private static void iris$allowInvalidPaths(char c, CallbackInfoReturnable<Boolean> cir) {
		if (c >= 'A' && c <= 'Z') {
			cir.setReturnValue(true);
		}
	}
}
