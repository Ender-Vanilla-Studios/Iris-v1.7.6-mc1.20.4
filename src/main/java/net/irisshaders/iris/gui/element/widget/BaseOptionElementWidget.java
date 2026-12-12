package net.irisshaders.iris.gui.element.widget;

import net.irisshaders.iris.gui.GuiUtil;
import net.irisshaders.iris.gui.NavigationController;
import net.irisshaders.iris.gui.screen.ShaderPackScreen;
import net.irisshaders.iris.shaderpack.option.menu.OptionMenuElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.navigation.NavigationDirection;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.Optional;

public abstract class BaseOptionElementWidget<T extends OptionMenuElement> extends CommentedElementWidget<T> {
	protected static final Text SET_TO_DEFAULT = Text.translatable("options.iris.setToDefault").formatted(Formatting.GREEN);
	protected static final Text DIVIDER = Text.literal(": ");

	protected MutableText unmodifiedLabel;
	protected ShaderPackScreen screen;
	protected NavigationController navigation;
	protected Text trimmedLabel;
	protected Text valueLabel;
	protected boolean usedKeyboard;
	private MutableText label;
	private boolean isLabelTrimmed;
	private int maxLabelWidth;
	private int valueSectionWidth;

	public BaseOptionElementWidget(T element) {
		super(element);
	}

	@Override
	public void init(ShaderPackScreen screen, NavigationController navigation) {
		this.screen = screen;
		this.navigation = navigation;
		this.valueLabel = null;
		this.trimmedLabel = null;
	}

	protected final void setLabel(MutableText label) {
		this.label = label.copy().append(DIVIDER);
		this.unmodifiedLabel = label;
	}

	protected final void updateRenderParams(int minValueSectionWidth) {
		// Check if we used the keyboard to access this value
		usedKeyboard = isFocused();

		// Lazy init of value label
		if (this.valueLabel == null) {
			this.valueLabel = createValueLabel();
		}

		// Determine the width of the value box
		TextRenderer font = MinecraftClient.getInstance().textRenderer;
		this.valueSectionWidth = Math.max(minValueSectionWidth, font.getWidth(this.valueLabel) + 8);

		// Determine maximum width of trimmed label
		this.maxLabelWidth = (bounds.width() - 8) - this.valueSectionWidth;

		// Lazy init of trimmed label, and make sure it is only trimmed when necessary
		if (this.trimmedLabel == null || font.getWidth(this.label) > this.maxLabelWidth != isLabelTrimmed) {
			updateLabels();
		}

		// Set whether the label has been trimmed (used when updating label and determining whether to render tooltips)
		this.isLabelTrimmed = font.getWidth(this.label) > this.maxLabelWidth;
	}

	protected final void renderOptionWithValue(DrawContext guiGraphics, boolean hovered, float sliderPosition, int sliderWidth) {
		GuiUtil.bindIrisWidgetsTexture();

		// Draw button background
		GuiUtil.drawButton(guiGraphics, bounds.position().x(), bounds.position().y(), bounds.width(), bounds.height(), hovered, false);

		// Draw the value box
		GuiUtil.drawButton(guiGraphics, bounds.getBoundingCoordinate(NavigationDirection.RIGHT) - (this.valueSectionWidth + 2), bounds.position().y() + 2, this.valueSectionWidth, bounds.height() - 4, false, true);

		// Draw the preview slider
		if (sliderPosition >= 0) {
			// Range of x values the slider can occupy
			int sliderSpace = (this.valueSectionWidth - 4) - sliderWidth;

			// Position of slider
			int sliderPos = (bounds.getBoundingCoordinate(NavigationDirection.RIGHT) - this.valueSectionWidth) + (int) (sliderPosition * sliderSpace);

			GuiUtil.drawButton(guiGraphics, sliderPos, bounds.position().y() + 4, sliderWidth, bounds.height() - 8, false, false);
		}

		TextRenderer font = MinecraftClient.getInstance().textRenderer;

		// Draw the label
		guiGraphics.drawTextWithShadow(font, this.trimmedLabel, bounds.position().x() + 6, bounds.position().y() + 7, 0xFFFFFF);
		// Draw the value label
		guiGraphics.drawTextWithShadow(font, this.valueLabel, (bounds.getBoundingCoordinate(NavigationDirection.RIGHT) - 2) - (int) (this.valueSectionWidth * 0.5) - (int) (font.getWidth(this.valueLabel) * 0.5), bounds.position().y() + 7, 0xFFFFFF);
	}

	protected final void renderOptionWithValue(DrawContext guiGraphics, boolean hovered) {
		this.renderOptionWithValue(guiGraphics, hovered, -1, 0);
	}

	protected final void tryRenderTooltip(DrawContext guiGraphics, int mouseX, int mouseY, boolean hovered) {
		if (Screen.hasShiftDown()) {
			renderTooltip(guiGraphics, SET_TO_DEFAULT, mouseX, mouseY, hovered);
		} else if (this.isLabelTrimmed && !this.screen.isDisplayingComment()) {
			renderTooltip(guiGraphics, this.unmodifiedLabel, mouseX, mouseY, hovered);
		}
	}

	protected final void renderTooltip(DrawContext guiGraphics, Text text, int mouseX, int mouseY, boolean hovered) {
		if (hovered) {
			ShaderPackScreen.TOP_LAYER_RENDER_QUEUE.add(() -> GuiUtil.drawTextPanel(MinecraftClient.getInstance().textRenderer, guiGraphics, text, mouseX + 2, mouseY - 16));
		}
	}

	protected final void updateLabels() {
		this.trimmedLabel = createTrimmedLabel();
		this.valueLabel = createValueLabel();
	}

	protected final Text createTrimmedLabel() {
		MutableText label = GuiUtil.shortenText(
			MinecraftClient.getInstance().textRenderer,
			this.label.copy(),
			this.maxLabelWidth);

		if (this.isValueModified()) {
			label = label.styled(style -> style.withColor(TextColor.fromRgb(0xffc94a)));
		}

		return label;
	}

	protected abstract Text createValueLabel();

	public abstract boolean applyNextValue();

	public abstract boolean applyPreviousValue();

	public abstract boolean applyOriginalValue();

	public abstract boolean isValueModified();

	public abstract @Nullable String getCommentKey();

	@Override
	public Optional<Text> getCommentTitle() {
		return Optional.of(this.unmodifiedLabel);
	}

	@Override
	public Optional<Text> getCommentBody() {
		return Optional.ofNullable(getCommentKey()).map(key -> I18n.hasTranslation(key) ? Text.translatable(key) : null);
	}

	@Override
	public boolean mouseClicked(double mx, double my, int button) {
		if (button == GLFW.GLFW_MOUSE_BUTTON_1 || button == GLFW.GLFW_MOUSE_BUTTON_2) {
			boolean refresh = false;

			if (Screen.hasShiftDown()) {
				refresh = applyOriginalValue();
			}
			if (!refresh) {
				if (button == GLFW.GLFW_MOUSE_BUTTON_1) {
					refresh = applyNextValue();
				} else {
					refresh = applyPreviousValue();
				}
			}

			if (refresh) {
				this.navigation.refresh();
			}

			GuiUtil.playButtonClickSound();

			return true;
		}
		return super.mouseClicked(mx, my, button);
	}

	@Override
	public boolean keyPressed(int keycode, int scancode, int modifiers) {
		if (keycode == InputUtil.GLFW_KEY_ENTER) {
			boolean refresh = Screen.hasControlDown()
				? applyOriginalValue()
				: (Screen.hasShiftDown() ? applyPreviousValue() : applyNextValue());

			if (refresh) {
				this.navigation.refresh();
			}

			GuiUtil.playButtonClickSound();

			return true;
		}

		return false;
	}
}
