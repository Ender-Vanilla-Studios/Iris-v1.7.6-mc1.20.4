package net.irisshaders.iris.mixin;

import net.irisshaders.iris.mixinterface.BiomeAmbienceInterface;
import net.irisshaders.iris.mixinterface.LocalPlayerInterface;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.sound.BiomeEffectSoundPlayer;
import net.minecraft.client.util.ClientPlayerTickable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

@Mixin(ClientPlayerEntity.class)
public class MixinLocalPlayer implements LocalPlayerInterface {
	@Shadow
	@Final
	private List<ClientPlayerTickable> tickables;

	@Override
	public float getCurrentConstantMood() {
		for(ClientPlayerTickable ambientSoundHandler : this.tickables) {
			if (ambientSoundHandler instanceof BiomeEffectSoundPlayer) {
				return ((BiomeAmbienceInterface)ambientSoundHandler).getConstantMood();
			}
		}

		return 0.0F;
	}
}
