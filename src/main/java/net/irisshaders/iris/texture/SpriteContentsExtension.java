package net.irisshaders.iris.texture;

import net.minecraft.client.texture.SpriteContents;
import org.jetbrains.annotations.Nullable;

public interface SpriteContentsExtension {
	@Nullable
	SpriteContents.AnimatorImpl getCreatedTicker();
}
