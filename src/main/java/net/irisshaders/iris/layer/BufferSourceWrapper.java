package net.irisshaders.iris.layer;

import net.irisshaders.batchedentityrendering.impl.Groupable;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import java.util.function.Function;

public class BufferSourceWrapper implements VertexConsumerProvider, Groupable {
	private final VertexConsumerProvider bufferSource;
	private final Function<RenderLayer, RenderLayer> typeChanger;

	public BufferSourceWrapper(VertexConsumerProvider bufferSource, Function<RenderLayer, RenderLayer> typeChanger) {
		this.bufferSource = bufferSource;
		this.typeChanger = typeChanger;
	}

	@Override
	public void startGroup() {
		if (bufferSource instanceof Groupable groupable) {
			groupable.startGroup();
		}
	}

	@Override
	public boolean maybeStartGroup() {
		if (bufferSource instanceof Groupable groupable) {
			return groupable.maybeStartGroup();
		}
		return false;
	}

	@Override
	public void endGroup() {
		if (bufferSource instanceof Groupable groupable) {
			groupable.endGroup();
		}
	}

	@Override
	public VertexConsumer getBuffer(RenderLayer renderType) {
		return bufferSource.getBuffer(typeChanger.apply(renderType));
	}
}
