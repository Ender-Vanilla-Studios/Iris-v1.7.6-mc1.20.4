package net.irisshaders.iris.texture.pbr;

import com.mojang.blaze3d.platform.TextureUtil;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.mixin.texture.SpriteContentsAnimatedTextureAccessor;
import net.irisshaders.iris.mixin.texture.SpriteContentsFrameInfoAccessor;
import net.irisshaders.iris.mixin.texture.SpriteContentsTickerAccessor;
import net.irisshaders.iris.texture.pbr.loader.AtlasPBRLoader.PBRTextureAtlasSprite;
import net.irisshaders.iris.texture.util.TextureManipulationUtil;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.SpriteContents;
import net.minecraft.client.texture.SpriteContents.AnimationFrame;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PBRAtlasTexture extends AbstractTexture implements PBRDumpable {
	protected final SpriteAtlasTexture atlasTexture;
	protected final PBRType type;
	protected final Identifier id;
	protected final Map<Identifier, PBRTextureAtlasSprite> texturesByName = new HashMap<>();
	protected final List<Sprite.TickableAnimation> animatedTextures = new ArrayList<>();
	protected int width;
	protected int height;
	protected int mipLevel;

	public PBRAtlasTexture(SpriteAtlasTexture atlasTexture, PBRType type) {
		this.atlasTexture = atlasTexture;
		this.type = type;
		id = new Identifier(atlasTexture.getId().getNamespace(), atlasTexture.getId().getPath().replace(".png", "") + type.getSuffix() + ".png");
	}

	public static void syncAnimation(SpriteContents.AnimatorImpl source, SpriteContents.AnimatorImpl target) {
		SpriteContentsTickerAccessor sourceAccessor = (SpriteContentsTickerAccessor) source;
		List<AnimationFrame> sourceFrames = ((SpriteContentsAnimatedTextureAccessor) sourceAccessor.getAnimationInfo()).getFrames();

		int ticks = 0;
		for (int f = 0; f < sourceAccessor.getFrame(); f++) {
			ticks += ((SpriteContentsFrameInfoAccessor) sourceFrames.get(f)).getTime();
		}

		SpriteContentsTickerAccessor targetAccessor = (SpriteContentsTickerAccessor) target;
		List<AnimationFrame> targetFrames = ((SpriteContentsAnimatedTextureAccessor) targetAccessor.getAnimationInfo()).getFrames();

		int cycleTime = 0;
		int frameCount = targetFrames.size();
		for (AnimationFrame frame : targetFrames) {
			cycleTime += ((SpriteContentsFrameInfoAccessor) frame).getTime();
		}
		ticks %= cycleTime;

		int targetFrame = 0;
		while (true) {
			int time = ((SpriteContentsFrameInfoAccessor) targetFrames.get(targetFrame)).getTime();
			if (ticks >= time) {
				targetFrame++;
				ticks -= time;
			} else {
				break;
			}
		}

		targetAccessor.setFrame(targetFrame);
		targetAccessor.setSubFrame(ticks + sourceAccessor.getSubFrame());
	}

	protected static void dumpSpriteNames(Path dir, String fileName, Map<Identifier, PBRTextureAtlasSprite> sprites) {
		Path path = dir.resolve(fileName + ".txt");
		try (BufferedWriter writer = Files.newBufferedWriter(path)) {
			for (Map.Entry<Identifier, PBRTextureAtlasSprite> entry : sprites.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList()) {
				PBRTextureAtlasSprite sprite = entry.getValue();
				writer.write(String.format(Locale.ROOT, "%s\tx=%d\ty=%d\tw=%d\th=%d%n", entry.getKey(), sprite.getX(), sprite.getY(), sprite.getContents().getWidth(), sprite.getContents().getHeight()));
			}
		} catch (IOException e) {
			Iris.logger.warn("Failed to write file {}", path, e);
		}
	}

	public PBRType getType() {
		return type;
	}

	public Identifier getAtlasId() {
		return id;
	}

	public void addSprite(PBRTextureAtlasSprite sprite) {
		texturesByName.put(sprite.getContents().getId(), sprite);
	}

	@Nullable
	public PBRTextureAtlasSprite getSprite(Identifier id) {
		return texturesByName.get(id);
	}

	public void clear() {
		animatedTextures.forEach(Sprite.TickableAnimation::close);
		texturesByName.clear();
		animatedTextures.clear();
	}

	public void upload(int atlasWidth, int atlasHeight, int mipLevel) {
		int glId = getGlId();
		TextureUtil.prepareImage(glId, mipLevel, atlasWidth, atlasHeight);
		TextureManipulationUtil.fillWithColor(glId, mipLevel, type.getDefaultValue());
		width = atlasWidth;
		height = atlasHeight;
		this.mipLevel = mipLevel;

		for (PBRTextureAtlasSprite sprite : texturesByName.values()) {
			try {
				uploadSprite(sprite);
			} catch (Throwable throwable) {
				CrashReport crashReport = CrashReport.create(throwable, "Stitching texture atlas");
				CrashReportSection crashReportCategory = crashReport.addElement("Texture being stitched together");
				crashReportCategory.add("Atlas path", id);
				crashReportCategory.add("Sprite", sprite);
				throw new CrashException(crashReport);
			}
		}

		PBRAtlasHolder pbrHolder = ((TextureAtlasExtension) atlasTexture).getOrCreatePBRHolder();

		switch (type) {
			case NORMAL:
				pbrHolder.setNormalAtlas(this);
				break;
			case SPECULAR:
				pbrHolder.setSpecularAtlas(this);
				break;
		}
	}

	public boolean tryUpload(int atlasWidth, int atlasHeight, int mipLevel) {
		try {
			upload(atlasWidth, atlasHeight, mipLevel);
			return true;
		} catch (Throwable t) {
			return false;
		}
	}

	protected void uploadSprite(PBRTextureAtlasSprite sprite) {
		Sprite.TickableAnimation spriteTicker = sprite.createAnimation();
		if (spriteTicker != null) {
			animatedTextures.add(spriteTicker);

			SpriteContents.AnimatorImpl sourceTicker = ((net.irisshaders.iris.texture.SpriteContentsExtension) sprite.getBaseSprite().getContents()).getCreatedTicker();
			SpriteContents.AnimatorImpl targetTicker = ((net.irisshaders.iris.texture.SpriteContentsExtension) sprite.getContents()).getCreatedTicker();
			if (sourceTicker != null && targetTicker != null) {
				syncAnimation(sourceTicker, targetTicker);

				SpriteContentsTickerAccessor tickerAccessor = (SpriteContentsTickerAccessor) targetTicker;
				SpriteContentsAnimatedTextureAccessor infoAccessor = (SpriteContentsAnimatedTextureAccessor) tickerAccessor.getAnimationInfo();

				infoAccessor.invokeUploadFrame(sprite.getX(), sprite.getY(), ((SpriteContentsFrameInfoAccessor) infoAccessor.getFrames().get(tickerAccessor.getFrame())).getIndex());
				return;
			}
		}

		sprite.upload();
	}

	public void cycleAnimationFrames() {
		bindTexture();
		for (Sprite.TickableAnimation ticker : animatedTextures) {
			ticker.tick();
		}
	}

	@Override
	public void close() {
		PBRAtlasHolder pbrHolder = ((TextureAtlasExtension) atlasTexture).getPBRHolder();
		if (pbrHolder != null) {
			switch (type) {
				case NORMAL:
					pbrHolder.setNormalAtlas(null);
					break;
				case SPECULAR:
					pbrHolder.setSpecularAtlas(null);
					break;
			}
		}
		clear();
	}

	@Override
	public void load(ResourceManager manager) {
	}

	@Override
	public void save(Identifier id, Path path) {
		String fileName = id.toUnderscoreSeparatedString();
		TextureUtil.writeAsPNG(path, fileName, getGlId(), mipLevel, width, height);
		dumpSpriteNames(path, fileName, texturesByName);
	}

	@Override
	public Identifier getDefaultDumpLocation() {
		return id;
	}
}
