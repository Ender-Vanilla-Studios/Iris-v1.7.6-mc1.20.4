package net.irisshaders.iris.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.mixinterface.BiomeAmbienceInterface;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.sound.BiomeEffectSoundPlayer;
import net.minecraft.sound.BiomeMoodSound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BiomeEffectSoundPlayer.class)
public class MixinBiomeAmbientSoundsHandler implements BiomeAmbienceInterface {
	@Shadow
	@Final
	private ClientPlayerEntity player;

	@Unique
	private float constantMoodiness;

	@Inject(method = "method_26271", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getLightLevel(Lnet/minecraft/world/LightType;Lnet/minecraft/util/math/BlockPos;)I", ordinal = 0))
	private void calculateConstantMoodiness(BiomeMoodSound ambientMoodSettings, CallbackInfo ci, @Local BlockPos blockPos) {
		int j = this.player.getWorld().getLightLevel(LightType.SKY, blockPos);
		if (j > 0) {
			this.constantMoodiness -= (float)j / (float)this.player.getWorld().getMaxLightLevel() * 0.001F;
		} else {
			this.constantMoodiness -= (float)(this.player.getWorld().getLightLevel(LightType.BLOCK, blockPos) - 1) / (float)ambientMoodSettings.getCultivationTicks();
		}

		this.constantMoodiness = MathHelper.clamp(constantMoodiness, 0.0f, 1.0f);
	}

	@Override
	public float getConstantMood() {
		return constantMoodiness;
	}
}
