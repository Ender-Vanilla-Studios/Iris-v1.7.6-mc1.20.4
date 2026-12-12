package net.irisshaders.batchedentityrendering.impl;

import net.minecraft.client.render.BufferRenderer;

public class BufferSegmentRenderer {
	public BufferSegmentRenderer() {
	}

	/**
	 * Sets up the render type, draws the buffer, and then tears down the render type.
	 */
	public void draw(BufferSegment segment) {
		if (segment.renderedBuffer() != null) {
			segment.type().startDrawing();
			drawInner(segment);
			segment.type().endDrawing();
		}
	}

	/**
	 * Like draw(), but it doesn't setup / tear down the render type.
	 */
	public void drawInner(BufferSegment segment) {
		BufferRenderer.drawWithGlobalProgram(segment.renderedBuffer());
	}
}
