package net.irisshaders.iris.compat.sodium.mixin.directional_shading;

import me.jellysquid.mods.sodium.client.model.light.flat.FlatLightPipeline;
import net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FlatLightPipeline.class)
public class MixinFlatLightPipeline {
	@Redirect(method = "calculate", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/BlockRenderView;getBrightness(Lnet/minecraft/util/math/Direction;Z)F"))
	private float iris$getBrightness(BlockRenderView level, Direction direction, boolean shaded) {
		if (WorldRenderingSettings.INSTANCE.shouldDisableDirectionalShading()) {
			return 1.0F;
		} else {
			return level.getBrightness(direction, shaded);
		}
	}
}
