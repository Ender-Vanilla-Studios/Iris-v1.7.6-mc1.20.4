package net.irisshaders.iris.pathways;

import net.irisshaders.iris.layer.InnerWrappedRenderType;
import net.irisshaders.iris.layer.LightningRenderStateShard;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;

public class LightningHandler extends RenderLayer {
	public static final RenderLayer IRIS_LIGHTNING = new InnerWrappedRenderType("iris_lightning2", RenderLayer.of(
		"iris_lightning",
		VertexFormats.POSITION_COLOR,
		VertexFormat.DrawMode.QUADS,
		256,
		false,
		true,
		RenderLayer.MultiPhaseParameters.builder()
			.program(LIGHTNING_PROGRAM)
			.writeMaskState(ALL_MASK)
			.transparency(LIGHTNING_TRANSPARENCY)
			.target(WEATHER_TARGET)
			.build(false)
	), new LightningRenderStateShard());

	public LightningHandler(String pRenderType0, VertexFormat pVertexFormat1, VertexFormat.DrawMode pVertexFormat$Mode2, int pInt3, boolean pBoolean4, boolean pBoolean5, Runnable pRunnable6, Runnable pRunnable7) {
		super(pRenderType0, pVertexFormat1, pVertexFormat$Mode2, pInt3, pBoolean4, pBoolean5, pRunnable6, pRunnable7);
	}
}
