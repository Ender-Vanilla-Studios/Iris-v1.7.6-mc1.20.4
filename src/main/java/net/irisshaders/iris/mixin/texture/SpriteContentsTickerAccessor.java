package net.irisshaders.iris.mixin.texture;

import net.minecraft.client.texture.SpriteContents;
import net.minecraft.client.texture.SpriteContents.Animation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SpriteContents.AnimatorImpl.class)
public interface SpriteContentsTickerAccessor {
	@Accessor("frame")
	int getFrame();

	@Accessor("frame")
	void setFrame(int frame);

	@Accessor("currentTime")
	int getSubFrame();

	@Accessor("currentTime")
	void setSubFrame(int subFrame);

	@Accessor("animation")
	Animation getAnimationInfo();
}
