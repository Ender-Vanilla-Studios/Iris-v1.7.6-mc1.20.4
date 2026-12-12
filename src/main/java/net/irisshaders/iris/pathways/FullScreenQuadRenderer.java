package net.irisshaders.iris.pathways;

import com.mojang.blaze3d.systems.RenderSystem;
import net.irisshaders.iris.gl.IrisRenderSystem;
import net.irisshaders.iris.helpers.VertexBufferHelper;
import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;

/**
 * Renders a full-screen textured quad to the screen. Used in composite / deferred rendering.
 */
public class FullScreenQuadRenderer {
	public static final FullScreenQuadRenderer INSTANCE = new FullScreenQuadRenderer();

	private final VertexBuffer quad;

	private FullScreenQuadRenderer() {
		BufferBuilder bufferBuilder = new BufferBuilder(VertexFormats.POSITION_TEXTURE.getVertexSizeByte() * 4);
		bufferBuilder.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
		bufferBuilder.vertex(0.0F, 0.0F, 0.0F).texture(0.0F, 0.0F).next();
		bufferBuilder.vertex(1.0F, 0.0F, 0.0F).texture(1.0F, 0.0F).next();
		bufferBuilder.vertex(1.0F, 1.0F, 0.0F).texture(1.0F, 1.0F).next();
		bufferBuilder.vertex(0.0F, 1.0F, 0.0F).texture(0.0F, 1.0F).next();
		BufferBuilder.BuiltBuffer renderedBuffer = bufferBuilder.end();

		quad = new VertexBuffer(VertexBuffer.Usage.STATIC);
		quad.bind();
		quad.upload(renderedBuffer);
		VertexBuffer.unbind();
	}

	public void render() {
		begin();

		renderQuad();

		end();
	}

	public void begin() {
		((VertexBufferHelper) quad).saveBinding();
		RenderSystem.disableDepthTest();
		BufferRenderer.reset();
		quad.bind();
	}

	public void renderQuad() {
		IrisRenderSystem.overridePolygonMode();
		quad.draw();
		IrisRenderSystem.restorePolygonMode();
	}

	public void end() {
		// NB: No need to clear the buffer state by calling glDisableVertexAttribArray - this VAO will always
		// have the same format, and buffer state is only associated with a given VAO, so we can keep it bound.
		//
		// Using quad.getFormat().clearBufferState() causes some Intel drivers to freak out:
		// https://github.com/IrisShaders/Iris/issues/1214

		RenderSystem.enableDepthTest();
		((VertexBufferHelper) quad).restoreBinding();
	}
}
