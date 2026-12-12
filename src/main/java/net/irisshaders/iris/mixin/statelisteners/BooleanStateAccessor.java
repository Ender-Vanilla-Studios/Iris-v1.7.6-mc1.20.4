package net.irisshaders.iris.mixin.statelisteners;

import com.mojang.blaze3d.platform.GlStateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GlStateManager.CapabilityTracker.class)
public interface BooleanStateAccessor {
	@Accessor("state")
	boolean isEnabled();
}
