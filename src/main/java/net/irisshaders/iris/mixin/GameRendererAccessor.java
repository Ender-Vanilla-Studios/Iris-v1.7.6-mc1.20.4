package net.irisshaders.iris.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRenderer.class)
public interface GameRendererAccessor {
	@Accessor
	boolean getRenderHand();

	@Accessor("renderingPanorama")
	boolean getPanoramicMode();

	@Invoker
	void invokeBobView(MatrixStack poseStack, float tickDelta);

	@Invoker("tiltViewWhenHurt")
	void invokeBobHurt(MatrixStack poseStack, float tickDelta);

	@Invoker
	double invokeGetFov(Camera camera, float tickDelta, boolean b);

	@Invoker("shouldRenderBlockOutline")
	boolean shouldRenderBlockOutlineA();
}
