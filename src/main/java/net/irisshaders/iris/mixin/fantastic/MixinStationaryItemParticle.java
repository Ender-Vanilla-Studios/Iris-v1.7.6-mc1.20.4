package net.irisshaders.iris.mixin.fantastic;

import net.minecraft.block.BlockState;
import net.minecraft.client.particle.BlockMarkerParticle;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockMarkerParticle.class)
public class MixinStationaryItemParticle {
	@Unique
	private boolean isOpaque;

	@Inject(method = "<init>", at = @At("RETURN"))
	private void iris$resolveTranslucency(ClientWorld clientLevel, double d, double e, double f, BlockState blockState, CallbackInfo ci) {
		RenderLayer type = RenderLayers.getBlockLayer(blockState);

		if (type == RenderLayer.getSolid() || type == RenderLayer.getCutout() || type == RenderLayer.getCutoutMipped()) {
			isOpaque = true;
		}
	}

	@Inject(method = "getType", at = @At("HEAD"), cancellable = true)
	private void iris$overrideParticleRenderType(CallbackInfoReturnable<ParticleTextureSheet> cir) {
		if (isOpaque) {
			cir.setReturnValue(ParticleTextureSheet.TERRAIN_SHEET);
		}
	}
}
