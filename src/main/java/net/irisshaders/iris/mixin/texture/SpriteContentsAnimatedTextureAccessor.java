package net.irisshaders.iris.mixin.texture;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;
import net.minecraft.client.texture.SpriteContents;

@Mixin(SpriteContents.Animation.class)
public interface SpriteContentsAnimatedTextureAccessor {
	@Accessor("frames")
	List<SpriteContents.AnimationFrame> getFrames();

	@Invoker("upload")
	void invokeUploadFrame(int x, int y, int frameIndex);
}
