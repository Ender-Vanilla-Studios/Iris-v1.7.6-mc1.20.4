package net.irisshaders.iris.mixin;

import net.minecraft.client.gl.ShaderStage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ShaderStage.Type.class)
public interface ProgramTypeAccessor {
	@Invoker(value = "<init>")
	static ShaderStage.Type createProgramType(String name, int ordinal, String typeName, String extension, int glId) {
		throw new AssertionError();
	}
}
