package net.irisshaders.iris.gui.element.widget;

import net.irisshaders.iris.gui.NavigationController;
import net.irisshaders.iris.gui.screen.ShaderPackScreen;
import net.irisshaders.iris.shaderpack.option.menu.OptionMenuElement;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.navigation.GuiNavigation;
import net.minecraft.client.gui.navigation.GuiNavigationPath;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractElementWidget<T extends OptionMenuElement> implements Element, Selectable {
	public static final AbstractElementWidget<OptionMenuElement> EMPTY = new AbstractElementWidget<>(null) {
		@Override
		public void render(DrawContext guiGraphics, int mouseX, int mouseY, float tickDelta, boolean hovered) {
		}

		@Override
		public @Nullable GuiNavigationPath getNavigationPath(GuiNavigation pGuiEventListener0) {
			return null;
		}

		@Override
		public @NotNull ScreenRect getNavigationFocus() {
			return ScreenRect.empty();
		}
	};
	protected final T element;
	public ScreenRect bounds = ScreenRect.empty();
	private boolean focused;

	public AbstractElementWidget(T element) {
		this.element = element;
	}

	public void init(ShaderPackScreen screen, NavigationController navigation) {
	}

	public abstract void render(DrawContext guiGraphics, int mouseX, int mouseY, float tickDelta, boolean hovered);

	@Override
	public boolean mouseClicked(double mx, double my, int button) {
		return false;
	}

	@Override
	public boolean mouseReleased(double mx, double my, int button) {
		return false;
	}

	@Override
	public boolean keyPressed(int keycode, int scancode, int modifiers) {
		return false;
	}

	@Override
	public boolean isFocused() {
		return focused;
	}

	@Override
	public void setFocused(boolean focused) {
		this.focused = focused;
	}

	@Nullable
	@Override
	public GuiNavigationPath getNavigationPath(GuiNavigation pGuiEventListener0) {
		return (!isFocused()) ? GuiNavigationPath.of(this) : null;
	}

	@Override
	public ScreenRect getNavigationFocus() {
		return bounds;
	}

	@Override
	public SelectionType getType() {
		return SelectionType.NONE;
	}

	@Override
	public void appendNarrations(NarrationMessageBuilder p0) {

	}
}
