package net.irisshaders.iris.compat.v1204;

import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;

/**
 * Compatibility layer between the Iris 1.7.6 feature code and the Minecraft 1.20.4 base
 * (the API surface of the Iris 1.7.2 branch).
 * <p>
 * Every anchor that differs between the 1.7.6 code base and the 1.20.4 game is declared here once,
 * so the feature code itself stays version agnostic and all version specific knowledge is
 * isolated in a single place.
 * </p>
 */
public final class IrisV1204Compat {
	private IrisV1204Compat() {
	}

	// ---------------------------------------------------------------------
	// WorldRenderer (LevelRenderer in mojmap)
	// ---------------------------------------------------------------------

	public static final String WORLD_RENDERER_RENDER =
			"Lnet/minecraft/client/render/WorldRenderer;render(Lnet/minecraft/client/util/math/MatrixStack;FJZLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/GameRenderer;Lnet/minecraft/client/render/LightmapTextureManager;Lorg/joml/Matrix4f;)V";

	public static final String WORLD_RENDERER_RENDER_SKY =
			"Lnet/minecraft/client/render/WorldRenderer;renderSky(Lnet/minecraft/client/util/math/MatrixStack;Lorg/joml/Matrix4f;FLnet/minecraft/client/render/Camera;ZLjava/lang/Runnable;)V";

	public static final String WORLD_RENDERER_RENDER_CLOUDS =
			"Lnet/minecraft/client/render/WorldRenderer;renderClouds(Lnet/minecraft/client/util/math/MatrixStack;Lorg/joml/Matrix4f;FDDD)V";

	public static final String WORLD_RENDERER_RENDER_WEATHER =
			"Lnet/minecraft/client/render/WorldRenderer;renderWeather(Lnet/minecraft/client/render/LightmapTextureManager;FDDD)V";

	public static final String WORLD_RENDERER_RENDER_LAYER =
			"Lnet/minecraft/client/render/WorldRenderer;renderLayer(Lnet/minecraft/client/render/RenderLayer;Lnet/minecraft/client/util/math/MatrixStack;DDDLorg/joml/Matrix4f;)V";

	public static final String WORLD_RENDERER_SETUP_TERRAIN =
			"Lnet/minecraft/client/render/WorldRenderer;setupTerrain(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/Frustum;ZZ)V";

	public static final String WORLD_RENDERER_RENDER_WORLD_BORDER =
			"Lnet/minecraft/client/render/WorldRenderer;renderWorldBorder(Lnet/minecraft/client/render/Camera;)V";

	public static final String WORLD_RENDERER_FIELD_CHUNKS =
			"Lnet/minecraft/client/render/WorldRenderer;field_45616:Lit/unimi/dsi/fastutil/objects/ObjectArrayList;";

	public static final String WORLD_RENDERER_FIELD_NO_CULLING_BLOCK_ENTITIES =
			"Lnet/minecraft/client/render/WorldRenderer;noCullingBlockEntities:Ljava/util/Set;";

	// ---------------------------------------------------------------------
	// Sky anchors
	// ---------------------------------------------------------------------

	public static final String BACKGROUND_RENDERER_APPLY_FOG_COLOR =
			"Lnet/minecraft/client/render/BackgroundRenderer;applyFogColor()V";

	public static final String DIMENSION_EFFECTS_FOG_COLOR_OVERRIDE =
			"Lnet/minecraft/client/render/DimensionEffects;getFogColorOverride(FF)[F";

	public static final String CLIENT_WORLD_SKY_ANGLE =
			"Lnet/minecraft/client/world/ClientWorld;getSkyAngle(F)F";

	public static final String CLIENT_WORLD_SKY_ANGLE_RADIANS =
			"Lnet/minecraft/client/world/ClientWorld;getSkyAngleRadians(F)F";

	public static final String CLIENT_WORLD_STAR_BRIGHTNESS =
			"Lnet/minecraft/client/world/ClientWorld;method_23787(F)F";

	public static final String CAMERA_GET_POSITION =
			"Lnet/minecraft/client/render/Camera;getPos()Lnet/minecraft/util/math/Vec3d;";

	public static final String ROTATION_AXIS_ROTATION_DEGREES =
			"Lnet/minecraft/util/math/RotationAxis;rotationDegrees(F)Lorg/joml/Quaternionf;";

	// ---------------------------------------------------------------------
	// Block rendering (1.7.6 used BlockRenderDispatcher.renderBatched / renderLiquid,
	// 1.20.4 exposes BlockRenderManager.renderBlock / renderFluid)
	// ---------------------------------------------------------------------

	public static final String BLOCK_RENDER_MANAGER_RENDER_BLOCK =
			"Lnet/minecraft/client/render/block/BlockRenderManager;renderBlock(Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;ZLnet/minecraft/util/math/random/Random;)V";

	public static final String BLOCK_RENDER_MANAGER_RENDER_FLUID =
			"Lnet/minecraft/client/render/block/BlockRenderManager;renderFluid(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/block/BlockState;Lnet/minecraft/fluid/FluidState;)V";

	public static final String CHUNK_BUILDER_REBUILD_TASK =
			"net.minecraft.client.render.chunk.ChunkBuilder$BuiltChunk$RebuildTask";

	public static final String CHUNK_BUILDER_REBUILD_TASK_RENDER =
			"Lnet/minecraft/client/render/chunk/ChunkBuilder$BuiltChunk$RebuildTask;render(FFFLnet/minecraft/client/render/chunk/BlockBufferBuilderStorage;)Lnet/minecraft/client/render/chunk/ChunkBuilder$BuiltChunk$RebuildTask$RenderData;";

	// ---------------------------------------------------------------------
	// Feature helpers
	// ---------------------------------------------------------------------

	/**
	 * The 1.7.6 code base expects {@code BlockState#getRenderShape()} (a RenderShape enum),
	 * which only exists on newer Minecraft versions. On 1.20.4 the equivalent information is
	 * carried by {@link BlockRenderType}.
	 */
	public static BlockRenderType renderTypeOf(BlockState state) {
		return state.getRenderType();
	}

	/**
	 * @return true when the block is rendered as a regular model (1.7.6 RenderShape#MODEL)
	 */
	public static boolean isModelRenderType(BlockState state) {
		return state.getRenderType() == BlockRenderType.MODEL;
	}
}
