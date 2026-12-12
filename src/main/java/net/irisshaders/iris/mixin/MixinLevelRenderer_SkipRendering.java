package net.irisshaders.iris.mixin;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.pipeline.IrisRenderingPipeline;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collections;
import java.util.Set;

@Mixin(WorldRenderer.class)
public class MixinLevelRenderer_SkipRendering {
	@Unique
	private static final ObjectArrayList<ChunkBuilder.BuiltChunk> EMPTY_LIST = new ObjectArrayList<>();

	@Shadow
	@Final
	private Set<BlockEntity> noCullingBlockEntities;

	@Shadow
	@Final
	private ObjectArrayList<ChunkBuilder.BuiltChunk> field_45616;

	@WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/WorldRenderer;setupTerrain(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/Frustum;ZZ)V"))
	private boolean skipSetupRender(WorldRenderer instance, Camera camera, Frustum frustum, boolean bl, boolean bl2) {
		if (Iris.getPipelineManager().getPipelineNullable() instanceof IrisRenderingPipeline pipeline) {
			return !pipeline.skipAllRendering();
		} else {
			return true;
		}
	}

	@WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/WorldRenderer;renderLayer(Lnet/minecraft/client/render/RenderLayer;Lnet/minecraft/client/util/math/MatrixStack;DDDLorg/joml/Matrix4f;)V"))
	private boolean skipRenderChunks(WorldRenderer instance, RenderLayer renderType, MatrixStack poseStack, double d, double e, double f, Matrix4f matrix4f) {
		if (Iris.getPipelineManager().getPipelineNullable() instanceof IrisRenderingPipeline pipeline) {
			return !pipeline.skipAllRendering();
		} else {
			return true;
		}
	}

	@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/world/ClientWorld;getEntities()Ljava/lang/Iterable;"))
	private Iterable<Entity> skipRenderEntities(ClientWorld instance, Operation<Iterable<Entity>> original) {
		if (Iris.getPipelineManager().getPipelineNullable() instanceof IrisRenderingPipeline pipeline && pipeline.skipAllRendering()) {
			return Collections.emptyList();
		} else {
			return original.call(instance);
		}
	}

	@WrapOperation(method = "render", at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/WorldRenderer;field_45616:Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"))
	private ObjectArrayList<ChunkBuilder.BuiltChunk> skipLocalBlockEntities(WorldRenderer instance, Operation<ObjectArrayList<ChunkBuilder.BuiltChunk>> original) {
		if (Iris.getPipelineManager().getPipelineNullable() instanceof IrisRenderingPipeline pipeline && pipeline.skipAllRendering()) {
			return EMPTY_LIST;
		} else {
			return original.call(instance);
		}
	}

	@WrapOperation(method = "render", at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/WorldRenderer;noCullingBlockEntities:Ljava/util/Set;"))
	private Set<BlockEntity> skipGlobalBlockEntities(WorldRenderer instance, Operation<Set<BlockEntity>> original) {
		if (Iris.getPipelineManager().getPipelineNullable() instanceof IrisRenderingPipeline pipeline && pipeline.skipAllRendering()) {
			return Collections.emptySet();
		} else {
			return original.call(instance);
		}
	}
}
