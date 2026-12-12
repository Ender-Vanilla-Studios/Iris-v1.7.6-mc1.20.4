package net.irisshaders.iris.shadows;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;

public class ShadowRenderingState {
	private static BlockEntityRenderFunction function = (ShadowRenderer::renderBlockEntities);

	public static boolean areShadowsCurrentlyBeingRendered() {
		return ShadowRenderer.ACTIVE;
	}

	public static void setBlockEntityRenderFunction(BlockEntityRenderFunction function) {
		ShadowRenderingState.function = function;
	}

	public static int renderBlockEntities(ShadowRenderer shadowRenderer, VertexConsumerProvider.Immediate bufferSource, MatrixStack modelView, Camera camera, double cameraX, double cameraY, double cameraZ, float tickDelta, boolean hasEntityFrustum, boolean lightsOnly) {
		return function.renderBlockEntities(shadowRenderer, bufferSource, modelView, camera, cameraX, cameraY, cameraZ, tickDelta, hasEntityFrustum, lightsOnly);
	}

	public static int getRenderDistance() {
		return ShadowRenderer.renderDistance;
	}

	public interface BlockEntityRenderFunction {
		int renderBlockEntities(ShadowRenderer shadowRenderer, VertexConsumerProvider.Immediate bufferSource, MatrixStack modelView, Camera camera, double cameraX, double cameraY, double cameraZ, float tickDelta, boolean hasEntityFrustum, boolean lightsOnly);
	}
}
