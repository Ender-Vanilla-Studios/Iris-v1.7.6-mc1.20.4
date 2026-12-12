package net.irisshaders.iris.mixin.vertices.immediate;

import net.irisshaders.iris.vertices.ExtendingBufferBuilder;
import net.irisshaders.iris.vertices.ImmediateState;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Quick optimization to disable the extended vertex format outside of level rendering if we're using a BufferSource.
 * This is a heuristic that should hopefully work almost always because of how people use BufferSource.
 */
@Mixin(VertexConsumerProvider.Immediate.class)
public class MixinBufferSource {
	@Redirect(method = "getBuffer",
		at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/render/BufferBuilder;begin(Lnet/minecraft/client/render/VertexFormat$DrawMode;Lnet/minecraft/client/render/VertexFormat;)V"))
	private void iris$redirectBegin(BufferBuilder bufferBuilder, VertexFormat.DrawMode drawMode, VertexFormat vertexFormat) {
		if (iris$notRenderingLevel()) {
			((ExtendingBufferBuilder) bufferBuilder).iris$beginWithoutExtending(drawMode, vertexFormat);
		} else {
			bufferBuilder.begin(drawMode, vertexFormat);
		}
	}

	@Inject(method = "draw(Lnet/minecraft/client/render/RenderLayer;)V",
		at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/render/RenderLayer;draw(Lnet/minecraft/client/render/BufferBuilder;Lcom/mojang/blaze3d/systems/VertexSorter;)V"))
	private void iris$beforeFlushBuffer(RenderLayer renderType, CallbackInfo ci) {
		if (iris$notRenderingLevel()) {
			ImmediateState.renderWithExtendedVertexFormat = false;
		}
	}

	@Inject(method = "draw(Lnet/minecraft/client/render/RenderLayer;)V",
		at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/render/RenderLayer;draw(Lnet/minecraft/client/render/BufferBuilder;Lcom/mojang/blaze3d/systems/VertexSorter;)V",
			shift = At.Shift.AFTER))
	private void iris$afterFlushBuffer(RenderLayer renderType, CallbackInfo ci) {
		if (iris$notRenderingLevel()) {
			ImmediateState.renderWithExtendedVertexFormat = true;
		}
	}

	private boolean iris$notRenderingLevel() {
		return !ImmediateState.isRenderingLevel;
	}
}
