package net.irisshaders.iris.gui;

import net.minecraft.client.font.MultilineText;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;

public class FeatureMissingErrorScreen extends Screen {
	private final Screen parent;
	private final StringVisitable messageTemp;
	private MultilineText message;

	public FeatureMissingErrorScreen(Screen parent, Text title, Text message) {
		super(title);
		this.parent = parent;
		this.messageTemp = message;
	}

	@Override
	protected void init() {
		super.init();
		this.message = MultilineText.create(this.textRenderer, messageTemp, this.width - 50);
		this.addDrawableChild(ButtonWidget.builder(ScreenTexts.BACK, arg -> this.client.setScreen(parent)).dimensions(this.width / 2 - 100, 140, 200, 20).build());
	}

	@Override
	public void render(DrawContext guiGraphics, int mouseX, int mouseY, float delta) {
		this.renderBackground(guiGraphics, mouseX, mouseY, delta);
		guiGraphics.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 90, 0xFFFFFF);
		message.drawCenterWithShadow(guiGraphics, this.width / 2, 110, 9, 0xFFFFFF);
		super.render(guiGraphics, mouseX, mouseY, delta);
	}
}
