package net.irisshaders.iris.compat.sodium.impl.options;

import me.jellysquid.mods.sodium.client.gui.options.OptionFlag;
import me.jellysquid.mods.sodium.client.gui.options.OptionImpact;
import me.jellysquid.mods.sodium.client.gui.options.OptionImpl;
import me.jellysquid.mods.sodium.client.gui.options.control.ControlValueFormatter;
import me.jellysquid.mods.sodium.client.gui.options.control.CyclingControl;
import me.jellysquid.mods.sodium.client.gui.options.control.SliderControl;
import me.jellysquid.mods.sodium.client.gui.options.storage.MinecraftOptionsStorage;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.gui.option.IrisVideoSettings;
import net.irisshaders.iris.pathways.colorspace.ColorSpace;
import net.minecraft.client.option.GameOptions;
import net.minecraft.text.Text;
import java.io.IOException;

public class IrisSodiumOptions {
	public static OptionImpl<GameOptions, Integer> createMaxShadowDistanceSlider(MinecraftOptionsStorage vanillaOpts) {
		OptionImpl<GameOptions, Integer> maxShadowDistanceSlider = OptionImpl.createBuilder(int.class, vanillaOpts)
			.setName(Text.translatable("options.iris.shadowDistance"))
			.setTooltip(Text.translatable("options.iris.shadowDistance.sodium_tooltip"))
			.setControl(option -> new SliderControl(option, 0, 32, 1, translateVariableOrDisabled("options.chunks", "Disabled")))
			.setBinding((options, value) -> {
					IrisVideoSettings.shadowDistance = value;
					try {
						Iris.getIrisConfig().save();
					} catch (IOException e) {
						e.printStackTrace();
					}
				},
				options -> IrisVideoSettings.getOverriddenShadowDistance(IrisVideoSettings.shadowDistance))
			.setImpact(OptionImpact.HIGH)
			.setEnabled(true)
			.build();

		((OptionImplExtended) maxShadowDistanceSlider).iris$dynamicallyEnable(IrisVideoSettings::isShadowDistanceSliderEnabled);

		return maxShadowDistanceSlider;
	}

	public static OptionImpl<GameOptions, ColorSpace> createColorSpaceButton(MinecraftOptionsStorage vanillaOpts) {
		OptionImpl<GameOptions, ColorSpace> colorSpace = OptionImpl.createBuilder(ColorSpace.class, vanillaOpts)
			.setName(Text.translatable("options.iris.colorSpace"))
			.setTooltip(Text.translatable("options.iris.colorSpace.sodium_tooltip"))
			.setControl(option -> new CyclingControl<>(option, ColorSpace.class,
				new Text[]{Text.literal("sRGB"), Text.literal("DCI_P3"), Text.literal("Display P3"), Text.literal("REC2020"), Text.literal("Adobe RGB")}))
			.setBinding((options, value) -> {
					IrisVideoSettings.colorSpace = value;
					try {
						Iris.getIrisConfig().save();
					} catch (IOException e) {
						e.printStackTrace();
					}
				},
				options -> IrisVideoSettings.colorSpace)
			.setImpact(OptionImpact.LOW)
			.setEnabled(true)
			.build();


		return colorSpace;
	}

	static ControlValueFormatter translateVariableOrDisabled(String key, String disabled) {
		return (v) -> {
			return v == 0 ? Text.literal(disabled) : (Text.translatable(key, v));
		};
	}

	public static OptionImpl<GameOptions, SupportedGraphicsMode> createLimitedVideoSettingsButton(MinecraftOptionsStorage vanillaOpts) {
		return OptionImpl.createBuilder(SupportedGraphicsMode.class, vanillaOpts)
			.setName(Text.translatable("options.graphics"))
			// TODO: State that Fabulous Graphics is incompatible with Shader Packs in the tooltip
			.setTooltip(Text.translatable("sodium.options.graphics_quality.tooltip"))
			.setControl(option -> new CyclingControl<>(option, SupportedGraphicsMode.class,
				new Text[]{Text.translatable("options.graphics.fast"), Text.translatable("options.graphics.fancy")}))
			.setBinding(
				(opts, value) -> opts.getGraphicsMode().setValue(value.toVanilla()),
				opts -> SupportedGraphicsMode.fromVanilla(opts.getGraphicsMode().getValue()))
			.setImpact(OptionImpact.HIGH)
			.setFlags(OptionFlag.REQUIRES_RENDERER_RELOAD)
			.build();
	}
}
