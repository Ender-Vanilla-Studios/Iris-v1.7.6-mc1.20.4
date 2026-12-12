package net.irisshaders.iris.vertices;

import com.google.common.collect.ImmutableMap;
import net.irisshaders.iris.Iris;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormatElement;
import net.minecraft.client.render.VertexFormats;

public class IrisVertexFormats {
	public static final VertexFormatElement ENTITY_ELEMENT;
	public static final VertexFormatElement ENTITY_ID_ELEMENT;
	public static final VertexFormatElement MID_TEXTURE_ELEMENT;
	public static final VertexFormatElement TANGENT_ELEMENT;
	public static final VertexFormatElement MID_BLOCK_ELEMENT;
	public static final VertexFormatElement PADDING_SHORT;

	public static final VertexFormat TERRAIN;
	public static final VertexFormat ENTITY;
	public static final VertexFormat GLYPH;
	public static final VertexFormat CLOUDS;

	static {
		ENTITY_ELEMENT = new VertexFormatElement(11, VertexFormatElement.ComponentType.SHORT, VertexFormatElement.Type.GENERIC, 2);
		ENTITY_ID_ELEMENT = new VertexFormatElement(11, VertexFormatElement.ComponentType.USHORT, VertexFormatElement.Type.UV, 3);
		MID_TEXTURE_ELEMENT = new VertexFormatElement(12, VertexFormatElement.ComponentType.FLOAT, VertexFormatElement.Type.GENERIC, 2);
		TANGENT_ELEMENT = new VertexFormatElement(13, VertexFormatElement.ComponentType.BYTE, VertexFormatElement.Type.GENERIC, 4);
		MID_BLOCK_ELEMENT = new VertexFormatElement(14, VertexFormatElement.ComponentType.BYTE, VertexFormatElement.Type.GENERIC, 3);
		PADDING_SHORT = new VertexFormatElement(1, VertexFormatElement.ComponentType.SHORT, VertexFormatElement.Type.PADDING, 1);

		ImmutableMap.Builder<String, VertexFormatElement> terrainElements = ImmutableMap.builder();
		ImmutableMap.Builder<String, VertexFormatElement> entityElements = ImmutableMap.builder();
		ImmutableMap.Builder<String, VertexFormatElement> glyphElements = ImmutableMap.builder();
		ImmutableMap.Builder<String, VertexFormatElement> cloudsElements = ImmutableMap.builder();

		terrainElements.put("Position", VertexFormats.POSITION_ELEMENT); // 12
		terrainElements.put("Color", VertexFormats.COLOR_ELEMENT); // 16
		terrainElements.put("UV0", VertexFormats.TEXTURE_ELEMENT); // 24
		terrainElements.put("UV2", VertexFormats.LIGHT_ELEMENT); // 28
		terrainElements.put("Normal", VertexFormats.NORMAL_ELEMENT); // 31
		terrainElements.put("Padding", VertexFormats.PADDING_ELEMENT); // 32
		terrainElements.put("mc_Entity", ENTITY_ELEMENT); // 36
		terrainElements.put("mc_midTexCoord", MID_TEXTURE_ELEMENT); // 44
		terrainElements.put("at_tangent", TANGENT_ELEMENT); // 48
		terrainElements.put("at_midBlock", MID_BLOCK_ELEMENT); // 51
		terrainElements.put("Padding2", VertexFormats.PADDING_ELEMENT); // 52

		entityElements.put("Position", VertexFormats.POSITION_ELEMENT); // 12
		entityElements.put("Color", VertexFormats.COLOR_ELEMENT); // 16
		entityElements.put("UV0", VertexFormats.TEXTURE_ELEMENT); // 24
		entityElements.put("UV1", VertexFormats.OVERLAY_ELEMENT); // 28
		entityElements.put("UV2", VertexFormats.LIGHT_ELEMENT); // 32
		entityElements.put("Normal", VertexFormats.NORMAL_ELEMENT); // 35
		entityElements.put("Padding", VertexFormats.PADDING_ELEMENT); // 36
		entityElements.put("iris_Entity", ENTITY_ID_ELEMENT); // 40
		entityElements.put("mc_midTexCoord", MID_TEXTURE_ELEMENT); // 48
		entityElements.put("at_tangent", TANGENT_ELEMENT); // 52
		entityElements.put("Padding2", PADDING_SHORT); // 52

		glyphElements.put("Position", VertexFormats.POSITION_ELEMENT); // 12
		glyphElements.put("Color", VertexFormats.COLOR_ELEMENT); // 16
		glyphElements.put("UV0", VertexFormats.TEXTURE_ELEMENT); // 24
		glyphElements.put("UV2", VertexFormats.LIGHT_ELEMENT); // 28
		glyphElements.put("Normal", VertexFormats.NORMAL_ELEMENT); // 31
		glyphElements.put("Padding", VertexFormats.PADDING_ELEMENT); // 32
		glyphElements.put("iris_Entity", ENTITY_ID_ELEMENT); // 38
		glyphElements.put("mc_midTexCoord", MID_TEXTURE_ELEMENT); // 46
		glyphElements.put("at_tangent", TANGENT_ELEMENT); // 50
		glyphElements.put("Padding2", PADDING_SHORT); // 52

		cloudsElements.put("Position", VertexFormats.POSITION_ELEMENT); // 12
		cloudsElements.put("Color", VertexFormats.COLOR_ELEMENT); // 16
		cloudsElements.put("Normal", VertexFormats.NORMAL_ELEMENT); // 31
		cloudsElements.put("Padding", VertexFormats.PADDING_ELEMENT); // 32

		TERRAIN = new VertexFormat(terrainElements.build());
		ENTITY = new VertexFormat(entityElements.build());
		GLYPH = new VertexFormat(glyphElements.build());
		CLOUDS = new VertexFormat(cloudsElements.build());
	}

	private static void debug(VertexFormat format) {
		Iris.logger.info("Vertex format: " + format + " with byte size " + format.getVertexSizeByte());
		int byteIndex = 0;
		for (VertexFormatElement element : format.getElements()) {
			Iris.logger.info(element + " @ " + byteIndex + " is " + element.getComponentType() + " " + element.getType());
			byteIndex += element.getByteLength();
		}
	}
}
