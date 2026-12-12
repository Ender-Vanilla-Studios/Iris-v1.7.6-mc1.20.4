package net.coderbot.iris.vertices;

import net.minecraft.client.render.VertexFormat;

/**
 * Legacy compatibility shim.
 * <p>
 * Sodium Extra (and other addons) look up {@code net.coderbot.iris.vertices.IrisVertexFormats}
 * reflectively to obtain the extended terrain vertex format used by Iris. This class was the
 * original home of the vertex format definitions before they were moved to
 * {@link net.irisshaders.iris.vertices.IrisVertexFormats}; the shim keeps the old name working.
 */
public final class IrisVertexFormats {
	public static final VertexFormat TERRAIN = net.irisshaders.iris.vertices.IrisVertexFormats.TERRAIN;
	public static final VertexFormat ENTITY = net.irisshaders.iris.vertices.IrisVertexFormats.ENTITY;
	public static final VertexFormat GLYPH = net.irisshaders.iris.vertices.IrisVertexFormats.GLYPH;
	public static final VertexFormat CLOUDS = net.irisshaders.iris.vertices.IrisVertexFormats.CLOUDS;

	private IrisVertexFormats() {
	}
}
