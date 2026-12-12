package net.irisshaders.iris.gui.debug;

import net.irisshaders.iris.gl.shader.ShaderCompileException;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.client.gui.widget.EmptyWidget;
import net.minecraft.client.gui.widget.GridWidget;
import net.minecraft.client.gui.widget.MultilineTextWidget;
import net.minecraft.client.gui.widget.Positioner;
import net.minecraft.client.gui.widget.ScrollableWidget;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public class DebugTextWidget
	extends ScrollableWidget {
	private final TextRenderer font;
	private final Content content;

	public DebugTextWidget(int i, int j, int k, int l, TextRenderer arg, Exception exception) {
		super(i, j, k, l, Text.empty());
		this.font = arg;
		this.content = this.buildContent(exception);
	}

	private Content buildContent(Exception exception) {
		if (exception instanceof ShaderCompileException sce) {
			return buildContentShader(sce);
		}
		ContentBuilder lv = new ContentBuilder(this.containerWidth());
		StackTraceElement[] elements = exception.getStackTrace();
		lv.addHeader(font, Text.literal("Error: "));
		lv.addSpacer(this.font.fontHeight);
		if (exception.getMessage() != null) {
			lv.addLine(font, Text.literal(exception.getMessage()));
		}
		lv.addSpacer(this.font.fontHeight);

		lv.addHeader(font, Text.literal("Stack trace: "));
		lv.addSpacer(this.font.fontHeight);

		for (int i = 0; i < elements.length; ++i) {
			StackTraceElement element = elements[i];
			if (element == null) continue;
			lv.addLine(font, Text.literal(element.toString()));
			if (i >= elements.length - 1) continue;
			lv.addSpacer(this.font.fontHeight);
		}
		return lv.build();
	}

	private Content buildContentShader(ShaderCompileException sce) {
		ContentBuilder lv = new ContentBuilder(this.containerWidth());
		lv.addHeader(font, Text.literal("Shader compile error in " + sce.getFilename() + ": "));
		lv.addSpacer(this.font.fontHeight);

		lv.addLine(font, Text.literal(sce.getError()));
		return lv.build();
	}

	@Override
	protected int getContentsHeight() {
		return this.content.container().getHeight();
	}

	@Override
	protected boolean overflows() {
		return this.getContentsHeight() > this.height;
	}

	@Override
	protected double getDeltaYPerScroll() {
		return this.font.fontHeight;
	}

	@Override
	protected void renderContents(DrawContext arg, int i, int j, float f) {
		int k = this.getY() + this.getPadding();
		int l = this.getX() + this.getPadding();
		arg.getMatrices().push();
		arg.getMatrices().translate(l, k, 0.0);
		this.content.container().forEachChild(element -> element.render(arg, i, j, f));
		arg.getMatrices().pop();
	}

	@Override
	protected void appendClickableNarrations(NarrationMessageBuilder arg) {
		arg.put(NarrationPart.TITLE, this.content.narration());
	}

	private int containerWidth() {
		return this.width - this.getPaddingDoubled();
	}

	record Content(GridWidget container, Text narration) {
	}

	static class ContentBuilder {
		private final int width;
		private final GridWidget grid;
		private final GridWidget.Adder helper;
		private final Positioner alignHeader;
		private final MutableText narration = Text.empty();

		public ContentBuilder(int i) {
			this.width = i;
			this.grid = new GridWidget();
			this.grid.getMainPositioner().alignLeft();
			this.helper = this.grid.createAdder(1);
			this.helper.add(EmptyWidget.ofWidth(i));
			this.alignHeader = this.helper.copyPositioner().alignHorizontalCenter().marginX(32);
		}

		public void addLine(TextRenderer arg, Text arg2) {
			this.addLine(arg, arg2, 0);
		}

		public void addLine(TextRenderer arg, Text arg2, int i) {
			this.helper.add(new MultilineTextWidget(this.width, 1, arg2, arg), this.helper.copyPositioner().marginBottom(i));
			this.narration.append(arg2).append("\n");
		}

		public void addHeader(TextRenderer arg, Text arg2) {
			this.helper.add(new MultilineTextWidget(this.width - 64, 1, arg2, arg).setCentered(true), this.alignHeader);
			this.narration.append(arg2).append("\n");
		}

		public void addSpacer(int i) {
			this.helper.add(EmptyWidget.ofHeight(i));
		}

		public Content build() {
			this.grid.refreshPositions();
			return new Content(this.grid, this.narration);
		}
	}
}
