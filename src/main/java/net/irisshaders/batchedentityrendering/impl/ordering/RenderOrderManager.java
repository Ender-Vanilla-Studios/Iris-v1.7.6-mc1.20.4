package net.irisshaders.batchedentityrendering.impl.ordering;

import net.irisshaders.batchedentityrendering.impl.TransparencyType;
import net.minecraft.client.render.RenderLayer;
import java.util.List;

public interface RenderOrderManager {
	void begin(RenderLayer type);

	void startGroup();

	boolean maybeStartGroup();

	void endGroup();

	void reset();

	void resetType(TransparencyType type);

	List<RenderLayer> getRenderOrder();
}
