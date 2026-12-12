package net.irisshaders.iris.uniforms;

import net.irisshaders.iris.gl.uniform.UniformHolder;
import net.irisshaders.iris.gl.uniform.UniformUpdateFrequency;
import net.irisshaders.iris.gui.option.IrisVideoSettings;
import net.irisshaders.iris.helpers.JomlConversions;
import net.irisshaders.iris.mixin.GameRendererAccessor;
import net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import org.joml.Math;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.Objects;
import java.util.stream.StreamSupport;

import static net.irisshaders.iris.gl.uniform.UniformUpdateFrequency.PER_FRAME;

public class IrisExclusiveUniforms {
	private static final Vector3d ZERO = new Vector3d(0);

	public static void addIrisExclusiveUniforms(UniformHolder uniforms) {
		WorldInfoUniforms.addWorldInfoUniforms(uniforms);

		uniforms.uniform1i(UniformUpdateFrequency.PER_TICK, "currentColorSpace", () -> IrisVideoSettings.colorSpace.ordinal());

		//All Iris-exclusive uniforms (uniforms which do not exist in either OptiFine or ShadersMod) should be registered here.
		uniforms.uniform1f(UniformUpdateFrequency.PER_FRAME, "thunderStrength", IrisExclusiveUniforms::getThunderStrength);
		uniforms.uniform1f(UniformUpdateFrequency.PER_TICK, "currentPlayerHealth", IrisExclusiveUniforms::getCurrentHealth);
		uniforms.uniform1f(UniformUpdateFrequency.PER_TICK, "maxPlayerHealth", IrisExclusiveUniforms::getMaxHealth);
		uniforms.uniform1f(UniformUpdateFrequency.PER_TICK, "currentPlayerHunger", IrisExclusiveUniforms::getCurrentHunger);
		uniforms.uniform1f(UniformUpdateFrequency.PER_TICK, "maxPlayerHunger", () -> 20);
		uniforms.uniform1f(UniformUpdateFrequency.PER_TICK, "currentPlayerArmor", IrisExclusiveUniforms::getCurrentArmor);
		uniforms.uniform1f(UniformUpdateFrequency.PER_TICK, "maxPlayerArmor", () -> 50);
		uniforms.uniform1f(UniformUpdateFrequency.PER_TICK, "currentPlayerAir", IrisExclusiveUniforms::getCurrentAir);
		uniforms.uniform1f(UniformUpdateFrequency.PER_TICK, "maxPlayerAir", IrisExclusiveUniforms::getMaxAir);
		uniforms.uniform1b(UniformUpdateFrequency.PER_FRAME, "firstPersonCamera", IrisExclusiveUniforms::isFirstPersonCamera);
		uniforms.uniform1b(UniformUpdateFrequency.PER_TICK, "isSpectator", IrisExclusiveUniforms::isSpectator);
		uniforms.uniform1i(PER_FRAME, "currentSelectedBlockId", IrisExclusiveUniforms::getCurrentSelectedBlockId);
		uniforms.uniform3f(PER_FRAME, "currentSelectedBlockPos", IrisExclusiveUniforms::getCurrentSelectedBlockPos);
		uniforms.uniform3d(UniformUpdateFrequency.PER_FRAME, "eyePosition", IrisExclusiveUniforms::getEyePosition);
		uniforms.uniform1f(UniformUpdateFrequency.PER_TICK, "cloudTime", CapturedRenderingState.INSTANCE::getCloudTime);
		uniforms.uniform3d(UniformUpdateFrequency.PER_FRAME, "relativeEyePosition", () -> CameraUniforms.getUnshiftedCameraPosition().sub(getEyePosition()));
		uniforms.uniform3d(UniformUpdateFrequency.PER_FRAME, "playerLookVector", () -> {
			if (MinecraftClient.getInstance().cameraEntity instanceof LivingEntity livingEntity) {
				return JomlConversions.fromVec3(livingEntity.getRotationVec(CapturedRenderingState.INSTANCE.getTickDelta()));
			} else {
				return ZERO;
			}
		});
		uniforms.uniform3d(UniformUpdateFrequency.PER_FRAME, "playerBodyVector", () -> JomlConversions.fromVec3(MinecraftClient.getInstance().getCameraEntity().getRotationVecClient()));
		Vector4f zero = new Vector4f(0, 0, 0, 0);
		uniforms.uniform4f(UniformUpdateFrequency.PER_TICK, "lightningBoltPosition", () -> {
			if (MinecraftClient.getInstance().world != null) {
				return StreamSupport.stream(MinecraftClient.getInstance().world.getEntities().spliterator(), false).filter(bolt -> bolt instanceof LightningEntity).findAny().map(bolt -> {
					Vector3d unshiftedCameraPosition = CameraUniforms.getUnshiftedCameraPosition();
					Vec3d vec3 = bolt.getLerpedPos(MinecraftClient.getInstance().getLastFrameDuration());
					return new Vector4f((float) (vec3.x - unshiftedCameraPosition.x), (float) (vec3.y - unshiftedCameraPosition.y), (float) (vec3.z - unshiftedCameraPosition.z), 1);
				}).orElse(zero);
			} else {
				return zero;
			}
		});
	}

	private static int getCurrentSelectedBlockId() {
		HitResult hitResult = MinecraftClient.getInstance().crosshairTarget;
		if (MinecraftClient.getInstance().world != null && ((GameRendererAccessor) MinecraftClient.getInstance().gameRenderer).shouldRenderBlockOutlineA() && hitResult != null && hitResult.getType() == HitResult.Type.BLOCK) {
			BlockPos blockPos4 = ((BlockHitResult)hitResult).getBlockPos();
			BlockState blockState = MinecraftClient.getInstance().world.getBlockState(blockPos4);
			if (!blockState.isAir() && MinecraftClient.getInstance().world.getWorldBorder().contains(blockPos4)) {
				return WorldRenderingSettings.INSTANCE.getBlockStateIds().getInt(blockState);
			}
		}

		return 0;
	}

	private static Vector3f getCurrentSelectedBlockPos() {
		HitResult hitResult = MinecraftClient.getInstance().crosshairTarget;
		if (MinecraftClient.getInstance().world != null && ((GameRendererAccessor) MinecraftClient.getInstance().gameRenderer).shouldRenderBlockOutlineA() && hitResult != null && hitResult.getType() == HitResult.Type.BLOCK) {
			BlockPos blockPos4 = ((BlockHitResult)hitResult).getBlockPos();
			return blockPos4.toCenterPos().subtract(MinecraftClient.getInstance().gameRenderer.getCamera().getPos()).toVector3f();
		}

		return new Vector3f(-256.0f);
	}

	private static float getThunderStrength() {
		// Note: Ensure this is in the range of 0 to 1 - some custom servers send out of range values.
		return Math.clamp(0.0F, 1.0F,
			MinecraftClient.getInstance().world.getThunderGradient(CapturedRenderingState.INSTANCE.getTickDelta()));
	}

	private static float getCurrentHealth() {
		if (MinecraftClient.getInstance().player == null || !MinecraftClient.getInstance().interactionManager.getCurrentGameMode().isSurvivalLike()) {
			return -1;
		}

		return MinecraftClient.getInstance().player.getHealth() / MinecraftClient.getInstance().player.getMaxHealth();
	}

	private static float getCurrentHunger() {
		if (MinecraftClient.getInstance().player == null || !MinecraftClient.getInstance().interactionManager.getCurrentGameMode().isSurvivalLike()) {
			return -1;
		}

		return MinecraftClient.getInstance().player.getHungerManager().getFoodLevel() / 20f;
	}

	private static float getCurrentAir() {
		if (MinecraftClient.getInstance().player == null || !MinecraftClient.getInstance().interactionManager.getCurrentGameMode().isSurvivalLike()) {
			return -1;
		}

		return (float) MinecraftClient.getInstance().player.getAir() / (float) MinecraftClient.getInstance().player.getMaxAir();
	}

	private static float getCurrentArmor() {
		if (MinecraftClient.getInstance().player == null || !MinecraftClient.getInstance().interactionManager.getCurrentGameMode().isSurvivalLike()) {
			return -1;
		}

		return MinecraftClient.getInstance().player.getArmor() / 50.0f;
	}

	private static float getMaxAir() {
		if (MinecraftClient.getInstance().player == null || !MinecraftClient.getInstance().interactionManager.getCurrentGameMode().isSurvivalLike()) {
			return -1;
		}

		return MinecraftClient.getInstance().player.getMaxAir();
	}

	private static float getMaxHealth() {
		if (MinecraftClient.getInstance().player == null || !MinecraftClient.getInstance().interactionManager.getCurrentGameMode().isSurvivalLike()) {
			return -1;
		}

		return MinecraftClient.getInstance().player.getMaxHealth();
	}


	private static boolean isFirstPersonCamera() {
		// If camera type is not explicitly third-person, assume it's first-person.
		return switch (MinecraftClient.getInstance().options.getPerspective()) {
			case THIRD_PERSON_BACK, THIRD_PERSON_FRONT -> false;
			default -> true;
		};
	}

	private static boolean isSpectator() {
		return MinecraftClient.getInstance().interactionManager.getCurrentGameMode() == GameMode.SPECTATOR;
	}

	private static Vector3d getEyePosition() {
		Objects.requireNonNull(MinecraftClient.getInstance().getCameraEntity());
		Vec3d pos = MinecraftClient.getInstance().getCameraEntity().getCameraPosVec(CapturedRenderingState.INSTANCE.getTickDelta());
		return new Vector3d(pos.x, pos.y, pos.z);
	}

	public static class WorldInfoUniforms {
		public static void addWorldInfoUniforms(UniformHolder uniforms) {
			ClientWorld level = MinecraftClient.getInstance().world;
			// TODO: Use level.dimensionType() coordinates for 1.18!
			uniforms.uniform1i(UniformUpdateFrequency.PER_FRAME, "bedrockLevel", () -> {
				if (level != null) {
					return level.getDimension().minY();
				} else {
					return 0;
				}
			});
			uniforms.uniform1f(UniformUpdateFrequency.PER_FRAME, "cloudHeight", () -> {
				if (level != null) {
					return level.getDimensionEffects().getCloudsHeight();
				} else {
					return 192.0;
				}
			});

			uniforms.uniform1i(UniformUpdateFrequency.PER_FRAME, "heightLimit", () -> {
				if (level != null) {
					return level.getDimension().height();
				} else {
					return 256;
				}
			});
			uniforms.uniform1i(UniformUpdateFrequency.PER_FRAME, "logicalHeightLimit", () -> {
				if (level != null) {
					return level.getDimension().logicalHeight();
				} else {
					return 256;
				}
			});
			uniforms.uniform1b(UniformUpdateFrequency.PER_FRAME, "hasCeiling", () -> {
				if (level != null) {
					return level.getDimension().hasCeiling();
				} else {
					return false;
				}
			});
			uniforms.uniform1b(UniformUpdateFrequency.PER_FRAME, "hasSkylight", () -> {
				if (level != null) {
					return level.getDimension().hasSkyLight();
				} else {
					return true;
				}
			});
			uniforms.uniform1f(UniformUpdateFrequency.PER_FRAME, "ambientLight", () -> {
				if (level != null) {
					return level.getDimension().ambientLight();
				} else {
					return 0f;
				}
			});

		}
	}
}
