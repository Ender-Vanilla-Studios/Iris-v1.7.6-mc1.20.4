package net.irisshaders.iris.mixin.sky;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.CameraSubmersionType;
import net.minecraft.client.render.DimensionEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Disables the sunrise / sunset effect when blindness is active or when submerged in a fluid.
 * <p>
 * Inspired by <a href="https://github.com/CaffeineMC/sodium-fabric/pull/710">this Sodium PR</a>, but this implementation
 * takes a far more conservative approach and only disables specific parts of sky rendering in high-fog
 * situations.
 */
@Mixin(DimensionEffects.class)
public class MixinDimensionSpecialEffects {
	@Inject(method = "getFogColorOverride", at = @At("HEAD"), cancellable = true)
	private void iris$getSunriseColor(float timeOfDay, float partialTicks, CallbackInfoReturnable<float[]> cir) {
		Entity cameraEntity = MinecraftClient.getInstance().getCameraEntity();
		boolean hasBlindness = cameraEntity instanceof LivingEntity
			&& ((LivingEntity) cameraEntity).hasStatusEffect(StatusEffects.BLINDNESS);

		if (hasBlindness) {
			cir.setReturnValue(null);
		}

		CameraSubmersionType fogType = MinecraftClient.getInstance().gameRenderer.getCamera().getSubmersionType();

		if (fogType != CameraSubmersionType.NONE) {
			cir.setReturnValue(null);
		}
	}
}
