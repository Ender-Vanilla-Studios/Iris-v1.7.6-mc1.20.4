package net.irisshaders.batchedentityrendering.impl;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.RenderLayer;

public record BufferSegment(BufferBuilder.BuiltBuffer renderedBuffer,
							RenderLayer type) {
}
