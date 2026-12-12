package net.irisshaders.iris.mixinterface;

import java.io.IOException;
import net.minecraft.resource.ResourceFactory;

public interface ShaderInstanceInterface {
	void iris$createExtraShaders(ResourceFactory factory, String name) throws IOException;
}
