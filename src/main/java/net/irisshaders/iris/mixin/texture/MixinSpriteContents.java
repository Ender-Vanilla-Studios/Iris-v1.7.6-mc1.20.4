package net.irisshaders.iris.mixin.texture;

import net.irisshaders.iris.Iris;
import net.irisshaders.iris.texture.SpriteContentsExtension;
import net.irisshaders.iris.texture.mipmap.CustomMipmapGenerator;
import net.minecraft.client.texture.Animator;
import net.minecraft.client.texture.MipmapHelper;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.SpriteContents;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpriteContents.class)
public class MixinSpriteContents implements SpriteContentsExtension {
	@Unique
	@Nullable
	private SpriteContents.AnimatorImpl createdTicker;

	@Redirect(method = "generateMipmaps", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/texture/MipmapHelper;getMipmapLevelsImages([Lnet/minecraft/client/texture/NativeImage;I)[Lnet/minecraft/client/texture/NativeImage;"))
	private NativeImage[] iris$redirectMipmapGeneration(NativeImage[] nativeImages, int mipLevel) {
		if (this instanceof CustomMipmapGenerator.Provider provider) {
			CustomMipmapGenerator generator = provider.getMipmapGenerator();
			if (generator != null) {
				try {
					return generator.generateMipLevels(nativeImages, mipLevel);
				} catch (Exception e) {
					Iris.logger.error("ERROR MIPMAPPING", e);
				}
			}
		}
		return MipmapHelper.getMipmapLevelsImages(nativeImages, mipLevel);
	}

	@Inject(method = "createAnimator()Lnet/minecraft/client/texture/Animator;", at = @At("RETURN"))
	private void onReturnCreateTicker(CallbackInfoReturnable<Animator> cir) {
		Animator ticker = cir.getReturnValue();
		if (ticker instanceof SpriteContents.AnimatorImpl innerTicker) {
			createdTicker = innerTicker;
		}
	}

	@Override
	@Nullable
	public SpriteContents.AnimatorImpl getCreatedTicker() {
		return createdTicker;
	}
}
