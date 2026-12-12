package net.irisshaders.iris.mixin;

import com.mojang.blaze3d.platform.GlStateManager;
import net.irisshaders.iris.gl.BooleanStateExtended;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GlStateManager.CapabilityTracker.class)
public class MixinBooleanState implements BooleanStateExtended {
	@Shadow
	private boolean state;
	@Shadow
	@Final
	private int cap;
	@Unique
	private boolean stateUnknown;

	@Inject(method = "setState", at = @At("HEAD"), cancellable = true)
	private void iris$setUnknownState(boolean enable, CallbackInfo ci) {
		if (stateUnknown) {
			ci.cancel();
			this.state = enable;
			stateUnknown = false;
			if (enable) {
				GL11.glEnable(this.cap);
			} else {
				GL11.glDisable(this.cap);
			}
		}
	}

	@Override
	public void setUnknownState() {
		stateUnknown = true;
	}
}
