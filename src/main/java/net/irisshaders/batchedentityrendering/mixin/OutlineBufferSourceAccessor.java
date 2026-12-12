package net.irisshaders.batchedentityrendering.mixin;

import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(OutlineVertexConsumerProvider.class)
public interface OutlineBufferSourceAccessor {
	@Accessor("parent")
	VertexConsumerProvider.Immediate getOutlineBufferSource();
}
