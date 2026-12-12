package net.irisshaders.batchedentityrendering.mixin;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.chunk.BlockBufferBuilderStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(BlockBufferBuilderStorage.class)
public interface BlockBufferBuilderStorageAccessor {
	@Accessor
	Map<RenderLayer, BufferBuilder> getBuilders();
}
