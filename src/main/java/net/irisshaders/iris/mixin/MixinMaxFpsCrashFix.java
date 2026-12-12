package net.irisshaders.iris.mixin;

import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * A workaround for when OptiFine has set the maxFps to zero in options.txt
 * <p>
 * Fun.
 */
@Mixin(GameOptions.class)
public abstract class MixinMaxFpsCrashFix {
	@Redirect(
		method = "accept",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/option/GameOptions$Visitor;accept(Ljava/lang/String;Lnet/minecraft/client/option/SimpleOption;)V"),
		slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=maxFps"), to = @At(value = "CONSTANT", args = "stringValue=graphicsMode")),
		allow = 1
	)
	private void iris$resetFramerateLimit(GameOptions.Visitor instance, String name, SimpleOption<Integer> option) {
		if (option.getValue() == 0) {
			// Return the default value of framerateLimit
			option.setValue(120);
		}

		instance.accept(name, option);
	}
}
