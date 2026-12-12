package net.irisshaders.batchedentityrendering.impl;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexFormat;

public class RenderTypeUtil {
	public static boolean isTriangleStripDrawMode(RenderLayer renderType) {
		return renderType.getDrawMode() == VertexFormat.DrawMode.TRIANGLE_STRIP;
	}
}
