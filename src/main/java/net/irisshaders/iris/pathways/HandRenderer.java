package net.irisshaders.iris.pathways;

import net.irisshaders.batchedentityrendering.impl.FullyBufferedMultiBufferSource;
import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.mixin.GameRendererAccessor;
import net.irisshaders.iris.pipeline.WorldRenderingPhase;
import net.irisshaders.iris.pipeline.WorldRenderingPipeline;
import net.irisshaders.iris.uniforms.CapturedRenderingState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.Hand;
import net.minecraft.world.GameMode;
import org.joml.Matrix4f;

public class HandRenderer {
	public static final HandRenderer INSTANCE = new HandRenderer();
	public static final float DEPTH = 0.125F;
	private final FullyBufferedMultiBufferSource bufferSource = new FullyBufferedMultiBufferSource();
	private boolean ACTIVE;
	private boolean renderingSolid;

	private void setupGlState(GameRenderer gameRenderer, Camera camera, MatrixStack poseStack, float tickDelta) {
		final MatrixStack.Entry pose = poseStack.peek();

		// We need to scale the matrix by 0.125 so the hand doesn't clip through blocks.
		Matrix4f scaleMatrix = new Matrix4f().scale(1F, 1F, DEPTH);
		scaleMatrix.mul(gameRenderer.getBasicProjectionMatrix(((GameRendererAccessor) gameRenderer).invokeGetFov(camera, tickDelta, false)));
		gameRenderer.loadProjectionMatrix(scaleMatrix);

		pose.getPositionMatrix().identity();
		pose.getNormalMatrix().identity();

		((GameRendererAccessor) gameRenderer).invokeBobHurt(poseStack, tickDelta);

		if (MinecraftClient.getInstance().options.getBobView().getValue()) {
			((GameRendererAccessor) gameRenderer).invokeBobView(poseStack, tickDelta);
		}
	}

	private boolean canRender(Camera camera, GameRenderer gameRenderer) {
		return !(!((GameRendererAccessor) gameRenderer).getRenderHand()
			|| camera.isThirdPerson()
			|| !(camera.getFocusedEntity() instanceof PlayerEntity)
			|| ((GameRendererAccessor) gameRenderer).getPanoramicMode()
			|| MinecraftClient.getInstance().options.hudHidden
			|| (camera.getFocusedEntity() instanceof LivingEntity && ((LivingEntity) camera.getFocusedEntity()).isSleeping())
			|| MinecraftClient.getInstance().interactionManager.getCurrentGameMode() == GameMode.SPECTATOR);
	}

	public boolean isHandTranslucent(Hand hand) {
		Item item = MinecraftClient.getInstance().player.getEquippedStack(hand == Hand.OFF_HAND ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND).getItem();

		if (item instanceof BlockItem) {
			return RenderLayers.getBlockLayer(((BlockItem) item).getBlock().getDefaultState()) == RenderLayer.getTranslucent();
		}

		return false;
	}

	public boolean isAnyHandTranslucent() {
		return isHandTranslucent(Hand.MAIN_HAND) || isHandTranslucent(Hand.OFF_HAND);
	}

	public void renderSolid(MatrixStack poseStack, float tickDelta, Camera camera, GameRenderer gameRenderer, WorldRenderingPipeline pipeline) {
		if (!canRender(camera, gameRenderer) || !IrisApi.getInstance().isShaderPackInUse()) {
			return;
		}

		ACTIVE = true;

		pipeline.setPhase(WorldRenderingPhase.HAND_SOLID);

		poseStack.push();

		MinecraftClient.getInstance().getProfiler().push("iris_hand");

		setupGlState(gameRenderer, camera, poseStack, tickDelta);

		renderingSolid = true;

		gameRenderer.firstPersonRenderer.renderItem(tickDelta, poseStack, bufferSource.getUnflushableWrapper(), MinecraftClient.getInstance().player, MinecraftClient.getInstance().getEntityRenderDispatcher().getLight(camera.getFocusedEntity(), tickDelta));

		MinecraftClient.getInstance().getProfiler().pop();

		bufferSource.readyUp();
		bufferSource.draw();

		gameRenderer.loadProjectionMatrix(CapturedRenderingState.INSTANCE.getGbufferProjection());

		poseStack.pop();

		renderingSolid = false;

		pipeline.setPhase(WorldRenderingPhase.NONE);

		ACTIVE = false;
	}

	public void renderTranslucent(MatrixStack poseStack, float tickDelta, Camera camera, GameRenderer gameRenderer, WorldRenderingPipeline pipeline) {
		if (!canRender(camera, gameRenderer) || !isAnyHandTranslucent() || !IrisApi.getInstance().isShaderPackInUse()) {
			return;
		}

		ACTIVE = true;

		pipeline.setPhase(WorldRenderingPhase.HAND_TRANSLUCENT);

		poseStack.push();

		MinecraftClient.getInstance().getProfiler().push("iris_hand_translucent");

		setupGlState(gameRenderer, camera, poseStack, tickDelta);

		gameRenderer.firstPersonRenderer.renderItem(tickDelta, poseStack, bufferSource, MinecraftClient.getInstance().player, MinecraftClient.getInstance().getEntityRenderDispatcher().getLight(camera.getFocusedEntity(), tickDelta));

		poseStack.pop();

		MinecraftClient.getInstance().getProfiler().pop();

		gameRenderer.loadProjectionMatrix(CapturedRenderingState.INSTANCE.getGbufferProjection());

		bufferSource.draw();

		pipeline.setPhase(WorldRenderingPhase.NONE);

		ACTIVE = false;
	}

	public boolean isActive() {
		return ACTIVE;
	}

	public boolean isRenderingSolid() {
		return renderingSolid;
	}

	public FullyBufferedMultiBufferSource getBufferSource() {
		return bufferSource;
	}
}
