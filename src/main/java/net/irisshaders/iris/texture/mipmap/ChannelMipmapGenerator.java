package net.irisshaders.iris.texture.mipmap;

import net.minecraft.util.math.ColorHelper;

public class ChannelMipmapGenerator extends AbstractMipmapGenerator {
	protected final BlendFunction redFunc;
	protected final BlendFunction greenFunc;
	protected final BlendFunction blueFunc;
	protected final BlendFunction alphaFunc;

	public ChannelMipmapGenerator(BlendFunction redFunc, BlendFunction greenFunc, BlendFunction blueFunc, BlendFunction alphaFunc) {
		this.redFunc = redFunc;
		this.greenFunc = greenFunc;
		this.blueFunc = blueFunc;
		this.alphaFunc = alphaFunc;
	}

	@Override
	public int blend(int c0, int c1, int c2, int c3) {
		return ColorHelper.Abgr.getAbgr(
			alphaFunc.blend(
				ColorHelper.Abgr.getAlpha(c0),
				ColorHelper.Abgr.getAlpha(c1),
				ColorHelper.Abgr.getAlpha(c2),
				ColorHelper.Abgr.getAlpha(c3)
			),
			blueFunc.blend(
				ColorHelper.Abgr.getBlue(c0),
				ColorHelper.Abgr.getBlue(c1),
				ColorHelper.Abgr.getBlue(c2),
				ColorHelper.Abgr.getBlue(c3)
			),
			greenFunc.blend(
				ColorHelper.Abgr.getGreen(c0),
				ColorHelper.Abgr.getGreen(c1),
				ColorHelper.Abgr.getGreen(c2),
				ColorHelper.Abgr.getGreen(c3)
			),
			redFunc.blend(
				ColorHelper.Abgr.getRed(c0),
				ColorHelper.Abgr.getRed(c1),
				ColorHelper.Abgr.getRed(c2),
				ColorHelper.Abgr.getRed(c3)
			)
		);
	}

	public interface BlendFunction {
		int blend(int v0, int v1, int v2, int v3);
	}
}
