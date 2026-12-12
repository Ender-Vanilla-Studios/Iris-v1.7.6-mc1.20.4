package net.irisshaders.iris.mixin;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.QuickPlay;
import net.minecraft.client.gui.screen.MessageScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.text.Text;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.level.LevelInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(QuickPlay.class)
public class MixinQuickPlayDev {
	@Inject(method = "startSingleplayer", at = @At("HEAD"), cancellable = true)
	private static void iris$createWorldIfDev(MinecraftClient minecraft, String string, CallbackInfo ci) {
		if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
			ci.cancel();

			if (!minecraft.getLevelStorage().levelExists(string)) {
				minecraft.createIntegratedServerLoader().createAndStart(string, new LevelInfo(string, GameMode.SURVIVAL, false, Difficulty.NORMAL, true, new GameRules(), DataConfiguration.SAFE_MODE),
					GeneratorOptions.createRandom(), WorldPresets::createDemoOptions, new TitleScreen());
			} else {
				minecraft.setScreenAndRender(new MessageScreen(Text.translatable("selectWorld.data_read")));
				minecraft.createIntegratedServerLoader().start(string, () -> {});
			}
		}
	}
}
