package net.irisshaders.iris.layer;

import net.irisshaders.batchedentityrendering.impl.BlendingStateHolder;
import net.irisshaders.batchedentityrendering.impl.TransparencyType;
import net.irisshaders.batchedentityrendering.impl.WrappableRenderType;
import net.irisshaders.iris.mixin.rendertype.RenderTypeAccessor;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

public class InnerWrappedRenderType extends RenderLayer implements WrappableRenderType, BlendingStateHolder {
	private final RenderPhase extra;
	private final RenderLayer wrapped;

	public InnerWrappedRenderType(String name, RenderLayer wrapped, RenderPhase extra) {
		super(name, wrapped.getVertexFormat(), wrapped.getDrawMode(), wrapped.getExpectedBufferSize(),
			wrapped.hasCrumbling(), shouldSortOnUpload(wrapped), wrapped::startDrawing, wrapped::endDrawing);

		this.extra = extra;
		this.wrapped = wrapped;
	}

	public static InnerWrappedRenderType wrapExactlyOnce(String name, RenderLayer wrapped, RenderPhase extra) {
		if (wrapped instanceof InnerWrappedRenderType) {
			wrapped = ((InnerWrappedRenderType) wrapped).unwrap();
		}

		return new InnerWrappedRenderType(name, wrapped, extra);
	}

	private static boolean shouldSortOnUpload(RenderLayer type) {
		return ((RenderTypeAccessor) type).shouldSortOnUpload();
	}

	@Override
	public void startDrawing() {
		super.startDrawing();

		extra.startDrawing();
	}

	@Override
	public void endDrawing() {
		extra.endDrawing();

		super.endDrawing();
	}

	@Override
	public RenderLayer unwrap() {
		return this.wrapped;
	}

	@Override
	public Optional<RenderLayer> getAffectedOutline() {
		return this.wrapped.getAffectedOutline();
	}

	@Override
	public boolean isOutline() {
		return this.wrapped.isOutline();
	}

	@Override
	public boolean equals(@Nullable Object object) {
		if (object == null) {
			return false;
		}

		if (object.getClass() != this.getClass()) {
			return false;
		}

		InnerWrappedRenderType other = (InnerWrappedRenderType) object;

		return Objects.equals(this.wrapped, other.wrapped) && Objects.equals(this.extra, other.extra);
	}

	@Override
	public int hashCode() {
		// Add two so that we don't have the exact same hash as the wrapped object.
		// This means that we won't have a guaranteed collision if we're inserted to a map alongside the unwrapped object.
		return this.wrapped.hashCode() + 2;
	}

	@Override
	public String toString() {
		return "iris_wrapped:" + this.wrapped.toString();
	}

	@Override
	public TransparencyType getTransparencyType() {
		return ((BlendingStateHolder) wrapped).getTransparencyType();
	}

	@Override
	public void setTransparencyType(TransparencyType transparencyType) {
		((BlendingStateHolder) wrapped).setTransparencyType(transparencyType);
	}
}
