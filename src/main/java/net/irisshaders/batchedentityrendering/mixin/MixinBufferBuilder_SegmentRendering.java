package net.irisshaders.batchedentityrendering.mixin;

import net.caffeinemc.mods.sodium.api.memory.MemoryIntrinsics;
import net.irisshaders.batchedentityrendering.impl.BufferBuilderExt;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.VertexFormat;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.ByteBuffer;

@Mixin(value = BufferBuilder.class, priority = 1010)
public class MixinBufferBuilder_SegmentRendering implements BufferBuilderExt {
	@Shadow
	private ByteBuffer buffer;

	@Shadow
	private VertexFormat format;

	@Shadow
	private int vertexCount;
	@Shadow
	private int elementOffset;
	@Unique
	private boolean dupeNextVertex;

	@Shadow
	private void grow() {
		throw new AssertionError("not shadowed");
	}

	@Override
	public void splitStrip() {
		if (vertexCount == 0) {
			// no strip to split, not building.
			return;
		}

		duplicateLastVertex();
		dupeNextVertex = true;
	}

	private void duplicateLastVertex() {
		int i = this.format.getVertexSizeByte();
		MemoryIntrinsics.copyMemory(MemoryUtil.memAddress(this.buffer, this.elementOffset - i), MemoryUtil.memAddress(this.buffer, this.elementOffset), i);
		this.elementOffset += i;
		++this.vertexCount;
		this.grow();
	}

	@Inject(method = "end", at = @At("RETURN"))
	private void batchedentityrendering$onEnd(CallbackInfoReturnable<BufferBuilder.BuiltBuffer> cir) {
		dupeNextVertex = false;
	}

	@Inject(method = "next", at = @At("RETURN"))
	private void batchedentityrendering$onNext(CallbackInfo ci) {
		if (dupeNextVertex) {
			dupeNextVertex = false;
			duplicateLastVertex();
		}
	}

	@Dynamic
	@Inject(method = "sodium$moveToNextVertex", at = @At("RETURN"), require = 0)
	private void batchedentityrendering$onNextSodium(CallbackInfo ci) {
		if (dupeNextVertex) {
			dupeNextVertex = false;
			duplicateLastVertex();
		}
	}
}
