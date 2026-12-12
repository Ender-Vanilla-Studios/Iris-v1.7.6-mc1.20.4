package net.irisshaders.iris.mixin;

import net.irisshaders.iris.pathways.LightningHandler;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.LightningEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LightningEntityRenderer.class)
public class MixinLightningBoltRenderer {
	@Redirect(method = "render(Lnet/minecraft/entity/LightningEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/RenderLayer;getLightning()Lnet/minecraft/client/render/RenderLayer;"))
	private RenderLayer iris$overrideTex() {
		return LightningHandler.IRIS_LIGHTNING;
	}
}
