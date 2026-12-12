package net.irisshaders.batchedentityrendering.mixin;

import net.irisshaders.batchedentityrendering.impl.BlendingStateHolder;
import net.irisshaders.batchedentityrendering.impl.TransparencyType;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.TexturedRenderLayers;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TexturedRenderLayers.class)
public class MixinSheets {
	@Shadow
	@Final
	private static RenderLayer ARMOR_TRIMS_RENDER_LAYER;

	@Inject(method = "<clinit>", at = @At("TAIL"))
	private static void setSheet(CallbackInfo ci) {
		((BlendingStateHolder) ARMOR_TRIMS_RENDER_LAYER).setTransparencyType(TransparencyType.OPAQUE_DECAL);
		((BlendingStateHolder) RenderLayer.getTextBackground()).setTransparencyType(TransparencyType.OPAQUE);
		((BlendingStateHolder) RenderLayer.getTextBackgroundSeeThrough()).setTransparencyType(TransparencyType.OPAQUE);
	}
}
