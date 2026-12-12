package net.irisshaders.iris.mixin.texture.pbr;

import net.irisshaders.iris.texture.pbr.PBRType;
import net.minecraft.client.texture.atlas.AtlasSource;
import net.minecraft.client.texture.atlas.DirectoryAtlasSource;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import java.util.function.BiConsumer;

@Mixin(DirectoryAtlasSource.class)
public class MixinDirectoryLister {
	@ModifyArgs(method = "load(Lnet/minecraft/resource/ResourceManager;Lnet/minecraft/client/texture/atlas/AtlasSource$SpriteRegions;)V", at = @At(value = "INVOKE", target = "Ljava/util/Map;forEach(Ljava/util/function/BiConsumer;)V", remap = false, ordinal = 0))
	private void iris$modifyForEachAction(Args args, ResourceManager resourceManager, AtlasSource.SpriteRegions output) {
		BiConsumer<? super Identifier, ? super Resource> action = args.get(0);
		BiConsumer<? super Identifier, ? super Resource> wrappedAction = (location, resource) -> {
			String basePath = PBRType.removeSuffix(location.getPath());
			if (basePath != null) {
				Identifier baseLocation = location.withPath(basePath);
				if (resourceManager.getResource(baseLocation).isPresent()) {
					return;
				}
			}
			action.accept(location, resource);
		};
		args.set(0, wrappedAction);
	}
}
