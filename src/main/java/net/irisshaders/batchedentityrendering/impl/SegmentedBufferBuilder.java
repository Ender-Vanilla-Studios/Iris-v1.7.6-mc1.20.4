package net.irisshaders.batchedentityrendering.impl;

import com.mojang.blaze3d.systems.RenderSystem;
import net.irisshaders.batchedentityrendering.mixin.RenderTypeAccessor;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class SegmentedBufferBuilder implements VertexConsumerProvider, MemoryTrackingBuffer {
	private final BufferBuilder buffer;
	private final List<BufferSegment> buffers;
	private RenderLayer currentType;

	public SegmentedBufferBuilder() {
		// 2 MB initial allocation
		this.buffer = new BufferBuilder(512 * 1024);
		this.buffers = new ArrayList<>();
		this.currentType = null;
	}

	private static boolean shouldSortOnUpload(RenderLayer type) {
		return ((RenderTypeAccessor) type).shouldSortOnUpload();
	}

	@Override
	public VertexConsumer getBuffer(RenderLayer renderType) {
		if (!Objects.equals(currentType, renderType)) {
			if (currentType != null) {
				if (shouldSortOnUpload(currentType)) {
					buffer.setSorter(RenderSystem.getVertexSorting());
				}

				buffers.add(new BufferSegment(Objects.requireNonNull(buffer.end()), currentType));
			}

			buffer.begin(renderType.getDrawMode(), renderType.getVertexFormat());

			currentType = renderType;
		}

		// Use duplicate vertices to break up triangle strips
		// https://developer.apple.com/library/archive/documentation/3DDrawing/Conceptual/OpenGLES_ProgrammingGuide/Art/degenerate_triangle_strip_2x.png
		// This works by generating zero-area triangles that don't end up getting rendered.
		// TODO: How do we handle DEBUG_LINE_STRIP?
		if (RenderTypeUtil.isTriangleStripDrawMode(currentType)) {
			((BufferBuilderExt) buffer).splitStrip();
		}

		return buffer;
	}

	public List<BufferSegment> getSegments() {
		if (currentType == null) {
			return Collections.emptyList();
		}

		if (shouldSortOnUpload(currentType)) {
			buffer.setSorter(RenderSystem.getVertexSorting());
		}

		buffers.add(new BufferSegment(Objects.requireNonNull(buffer.end()), currentType));

		currentType = null;

		List<BufferSegment> finalSegments = new ArrayList<>(buffers);

		buffers.clear();

		return finalSegments;
	}

	public List<BufferSegment> getSegmentsForType(TransparencyType transparencyType) {
		if (currentType == null) {
			return Collections.emptyList();
		}

		if (((BlendingStateHolder) currentType).getTransparencyType() == transparencyType) {
			if (shouldSortOnUpload(currentType)) {
				buffer.setSorter(RenderSystem.getVertexSorting());
			}

			buffers.add(new BufferSegment(Objects.requireNonNull(buffer.end()), currentType));

			currentType = null;
		}

		List<BufferSegment> finalSegments = buffers.stream().filter(segment -> ((BlendingStateHolder) segment.type()).getTransparencyType() == transparencyType).toList();

		buffers.removeAll(finalSegments);

		return finalSegments;
	}

	@Override
	public int getAllocatedSize() {
		return ((MemoryTrackingBuffer) buffer).getAllocatedSize();
	}

	@Override
	public int getUsedSize() {
		return ((MemoryTrackingBuffer) buffer).getUsedSize();
	}

	@Override
	public void freeAndDeleteBuffer() {
		((MemoryTrackingBuffer) buffer).freeAndDeleteBuffer();
	}
}
