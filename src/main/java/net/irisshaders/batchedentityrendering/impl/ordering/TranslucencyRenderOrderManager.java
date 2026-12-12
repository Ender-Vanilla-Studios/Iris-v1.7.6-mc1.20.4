package net.irisshaders.batchedentityrendering.impl.ordering;

import net.irisshaders.batchedentityrendering.impl.BlendingStateHolder;
import net.irisshaders.batchedentityrendering.impl.TransparencyType;
import net.irisshaders.batchedentityrendering.impl.WrappableRenderType;
import net.minecraft.client.render.RenderLayer;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;

public class TranslucencyRenderOrderManager implements RenderOrderManager {
	private final EnumMap<TransparencyType, LinkedHashSet<RenderLayer>> renderTypes;

	public TranslucencyRenderOrderManager() {
		renderTypes = new EnumMap<>(TransparencyType.class);

		for (TransparencyType type : TransparencyType.values()) {
			renderTypes.put(type, new LinkedHashSet<>());
		}
	}

	private static TransparencyType getTransparencyType(RenderLayer type) {
		while (type instanceof WrappableRenderType) {
			type = ((WrappableRenderType) type).unwrap();
		}

		if (type instanceof BlendingStateHolder) {
			return ((BlendingStateHolder) type).getTransparencyType();
		}

		// Default to "generally transparent" if we can't figure it out.
		return TransparencyType.GENERAL_TRANSPARENT;
	}

	public void begin(RenderLayer type) {
		renderTypes.get(getTransparencyType(type)).add(type);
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
		renderTypes.forEach((type, set) -> {
			set.clear();
		});
	}

	@Override
	public void resetType(TransparencyType type) {
		renderTypes.get(type).clear();
	}

	public List<RenderLayer> getRenderOrder() {
		int layerCount = 0;

		for (LinkedHashSet<RenderLayer> set : renderTypes.values()) {
			layerCount += set.size();
		}

		List<RenderLayer> allRenderTypes = new ArrayList<>(layerCount);

		for (LinkedHashSet<RenderLayer> set : renderTypes.values()) {
			allRenderTypes.addAll(set);
		}

		return allRenderTypes;
	}
}
