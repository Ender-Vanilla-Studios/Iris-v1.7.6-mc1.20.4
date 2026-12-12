package net.irisshaders.batchedentityrendering.impl.ordering;

import net.irisshaders.batchedentityrendering.impl.TransparencyType;
import net.minecraft.client.render.RenderLayer;
import java.util.LinkedHashSet;
import java.util.List;

public class SimpleRenderOrderManager implements RenderOrderManager {
	private final LinkedHashSet<RenderLayer> renderTypes;

	public SimpleRenderOrderManager() {
		renderTypes = new LinkedHashSet<>();
	}

	public void begin(RenderLayer type) {
		renderTypes.add(type);
	}

	public void startGroup() {
		// no-op
	}

	public boolean maybeStartGroup() {
		// no-op
		return false;
	}

	public void endGroup() {
		// no-op
	}

	@Override
	public void reset() {
		renderTypes.clear();
	}

	@Override
	public void resetType(TransparencyType type) {

	}

	public List<RenderLayer> getRenderOrder() {
		return List.copyOf(renderTypes);
	}
}
