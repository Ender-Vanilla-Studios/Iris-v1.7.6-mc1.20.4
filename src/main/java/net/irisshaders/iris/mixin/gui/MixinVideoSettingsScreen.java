package net.irisshaders.iris.mixin.gui;

import net.irisshaders.iris.gui.option.IrisVideoSettings;
import net.irisshaders.iris.gui.screen.ShaderPackScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.VideoOptionsScreen;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(VideoOptionsScreen.class)
public abstract class MixinVideoSettingsScreen extends Screen {
	protected MixinVideoSettingsScreen(Text title) {
		super(title);
	}

	@ModifyArg(
		method = "init",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/widget/OptionListWidget;addAll([Lnet/minecraft/client/option/SimpleOption;)V"
		),
		index = 0
	)
	private SimpleOption<?>[] iris$addShaderPackScreenButton(SimpleOption<?>[] $$0) {
		SimpleOption<?>[] options = new SimpleOption[$$0.length + 2];
		System.arraycopy($$0, 0, options, 0, $$0.length);
		options[options.length - 2] = new SimpleOption<>("options.iris.shaderPackSelection", SimpleOption.constantTooltip(Text.empty()), (arg, object) -> Text.empty(), SimpleOption.BOOLEAN, true, (parent) -> client.setScreen(new ShaderPackScreen(this)));
		options[options.length - 1] = IrisVideoSettings.RENDER_DISTANCE;
		return options;
	}
}
