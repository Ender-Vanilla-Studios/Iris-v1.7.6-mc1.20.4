package net.irisshaders.iris.texture.mipmap;

import net.minecraft.client.texture.NativeImage;
import org.jetbrains.annotations.Nullable;

public interface CustomMipmapGenerator {
	NativeImage[] generateMipLevels(NativeImage[] image, int mipLevel);

	interface Provider {
		@Nullable
		CustomMipmapGenerator getMipmapGenerator();
	}
}
