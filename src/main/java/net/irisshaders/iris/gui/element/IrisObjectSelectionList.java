package net.irisshaders.iris.gui.element;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.EntryListWidget;

public class IrisObjectSelectionList<E extends EntryListWidget.Entry<E>> extends EntryListWidget<E> {
	private final int listLeft;
	private final int listRight;
	public IrisObjectSelectionList(MinecraftClient client, int width, int height, int top, int bottom, int left, int right, int itemHeight) {
		super(client, width, bottom - top, top, itemHeight);

		this.listLeft = left;
		this.listRight = right;


	}

	@Override
	protected int getScrollbarPositionX() {
		// Position the scrollbar at the rightmost edge of the screen.
		// By default, the scrollbar is positioned moderately offset from the center.
		return width - 6;
	}

	public void select(int entry) {
		setSelected(this.getEntry(entry));
	}

	@Override
	protected void appendClickableNarrations(NarrationMessageBuilder p0) {

	}
}
