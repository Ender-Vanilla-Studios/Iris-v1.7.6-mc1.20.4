package net.irisshaders.batchedentityrendering.impl;

import net.minecraft.client.render.RenderLayer;

public interface WrappableRenderType {
	/**
	 * Returns the underlying wrapped RenderType. Might return itself if this RenderType doesn't wrap anything.
	 */
	RenderLayer unwrap();
}
