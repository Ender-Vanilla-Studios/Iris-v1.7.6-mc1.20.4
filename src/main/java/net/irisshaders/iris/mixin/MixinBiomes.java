package net.irisshaders.iris.mixin;

import net.irisshaders.iris.uniforms.BiomeUniforms;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BiomeKeys.class)
public class MixinBiomes {
	private static int currentId = 0;

	@Inject(method = "register", at = @At("TAIL"))
	private static void iris$registerBiome(String string, CallbackInfoReturnable<RegistryKey<Biome>> cir) {
		BiomeUniforms.getBiomeMap().put(cir.getReturnValue(), currentId++);
	}
}
