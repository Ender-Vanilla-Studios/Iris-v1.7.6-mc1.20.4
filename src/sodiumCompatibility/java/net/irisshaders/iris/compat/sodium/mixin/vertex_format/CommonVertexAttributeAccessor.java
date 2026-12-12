package net.irisshaders.iris.compat.sodium.mixin.vertex_format;

import net.caffeinemc.mods.sodium.api.vertex.attributes.CommonVertexAttribute;
import net.minecraft.client.render.VertexFormatElement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CommonVertexAttribute.class)
public interface CommonVertexAttributeAccessor {
	@Invoker(value = "<init>")
	static CommonVertexAttribute createCommonVertexElement(String name, int ordinal, VertexFormatElement element) {
		throw new AssertionError();
	}
}
