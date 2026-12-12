package net.irisshaders.iris.texture.pbr;

import net.minecraft.client.texture.Sprite;
import org.jetbrains.annotations.Nullable;

public class PBRSpriteHolder {
	protected Sprite normalSprite;
	protected Sprite specularSprite;

	@Nullable
	public Sprite getNormalSprite() {
		return normalSprite;
	}

	public void setNormalSprite(Sprite sprite) {
		normalSprite = sprite;
	}

	@Nullable
	public Sprite getSpecularSprite() {
		return specularSprite;
	}

	public void setSpecularSprite(Sprite sprite) {
		specularSprite = sprite;
	}

	public void close() {
		if (normalSprite != null) {
			normalSprite.getContents().close();

		}
		if (specularSprite != null) {
			specularSprite.getContents().close();
		}
	}
}
