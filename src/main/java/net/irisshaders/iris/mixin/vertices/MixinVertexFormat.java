package net.irisshaders.iris.mixin.vertices;

import net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings;
import net.irisshaders.iris.vertices.ImmediateState;
import net.irisshaders.iris.vertices.IrisVertexFormats;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ensures that the correct state for the extended vertex format is set up when needed.
 */
@Mixin(VertexFormat.class)
public class MixinVertexFormat {
	@Inject(method = "setupState", at = @At("HEAD"), cancellable = true)
	private void iris$onSetupBufferState(CallbackInfo ci) {
		if (WorldRenderingSettings.INSTANCE.shouldUseExtendedVertexFormat() && ImmediateState.renderWithExtendedVertexFormat) {
			if ((Object) this == VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL) {
				IrisVertexFormats.TERRAIN.setupState();

				ci.cancel();
			} else if ((Object) this == VertexFormats.POSITION_COLOR_TEXTURE_LIGHT) {
				IrisVertexFormats.GLYPH.setupState();

				ci.cancel();
			} else if ((Object) this == VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL) {
				IrisVertexFormats.ENTITY.setupState();

				ci.cancel();
			}
		}
	}

	@Inject(method = "clearState", at = @At("HEAD"), cancellable = true)
	private void iris$onClearBufferState(CallbackInfo ci) {
		if (WorldRenderingSettings.INSTANCE.shouldUseExtendedVertexFormat() && ImmediateState.renderWithExtendedVertexFormat) {
			if ((Object) this == VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL) {
				IrisVertexFormats.TERRAIN.clearState();

				ci.cancel();
			} else if ((Object) this == VertexFormats.POSITION_COLOR_TEXTURE_LIGHT) {
				IrisVertexFormats.GLYPH.clearState();

				ci.cancel();
			} else if ((Object) this == VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL) {
				IrisVertexFormats.ENTITY.clearState();

				ci.cancel();
			}
		}
	}
}
