package net.irisshaders.iris.mixin;

import net.irisshaders.iris.uniforms.CapturedRenderingState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.CameraSubmersionType;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
public class MixinFogRenderer {
	@Shadow
	private static float red, green, blue;

	@Inject(method = "applyFog", at = @At("HEAD"))
	private static void iris$setupLegacyWaterFog(Camera camera, BackgroundRenderer.FogType $$1, float $$2, boolean $$3, float $$4, CallbackInfo ci) {
		if (camera.getSubmersionType() == CameraSubmersionType.WATER) {
			Entity entity = camera.getFocusedEntity();

			float density = 0.05F;

			if (entity instanceof ClientPlayerEntity localPlayer) {
				density -= localPlayer.getUnderwaterVisibility() * localPlayer.getUnderwaterVisibility() * 0.03F;
				RegistryEntry<Biome> biome = localPlayer.getWorld().getBiome(localPlayer.getBlockPos());

				if (biome.isIn(BiomeTags.HAS_CLOSER_WATER_FOG)) {
					density += 0.005F;
				}
			}

			CapturedRenderingState.INSTANCE.setFogDensity(density);
		} else {
			CapturedRenderingState.INSTANCE.setFogDensity(-1.0F);
		}
	}

	@Inject(method = "render", at = @At("TAIL"))
	private static void render(Camera camera, float tickDelta, ClientWorld level, int i, float f, CallbackInfo ci) {
		CapturedRenderingState.INSTANCE.setFogColor(red, green, blue);
	}
}
