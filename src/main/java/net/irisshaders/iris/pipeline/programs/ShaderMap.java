package net.irisshaders.iris.pipeline.programs;

import java.util.function.Function;
import net.minecraft.client.gl.ShaderProgram;

/**
 * A specialized map mapping {@link ShaderKey} to {@link ShaderProgram}.
 * Avoids much of the complexity / overhead of an EnumMap while ultimately
 * fulfilling the same function.
 */
public class ShaderMap {
	private final ShaderProgram[] shaders;

	public ShaderMap(Function<ShaderKey, ShaderProgram> factory) {
		ShaderKey[] ids = ShaderKey.values();

		this.shaders = new ShaderProgram[ids.length];

		for (int i = 0; i < ids.length; i++) {
			this.shaders[i] = factory.apply(ids[i]);
		}
	}

	public ShaderProgram getShader(ShaderKey id) {
		return shaders[id.ordinal()];
	}
}
