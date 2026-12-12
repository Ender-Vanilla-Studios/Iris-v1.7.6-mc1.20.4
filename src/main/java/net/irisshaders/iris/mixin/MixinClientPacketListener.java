package net.irisshaders.iris.mixin;

import net.irisshaders.iris.Iris;
import net.irisshaders.iris.gl.shader.ShaderCompileException;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class MixinClientPacketListener {
	@Inject(method = "onGameJoin", at = @At("TAIL"))
	private void iris$showUpdateMessage(GameJoinS2CPacket a, CallbackInfo ci) {
		if (MinecraftClient.getInstance().player == null) {
			return;
		}

		Iris.getUpdateChecker().getUpdateMessage().ifPresent(msg ->
			MinecraftClient.getInstance().player.sendMessage(msg, false));

		Iris.getStoredError().ifPresent(e ->
			MinecraftClient.getInstance().player.sendMessage(Text.translatable(e instanceof ShaderCompileException ? "iris.load.failure.shader" : "iris.load.failure.generic").append(Text.literal("Copy Info").styled(arg -> arg.withUnderline(true).withColor(Formatting.BLUE).withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, e.getMessage())))), false));

		if (Iris.loadedIncompatiblePack()) {
			MinecraftClient.getInstance().inGameHud.setTitleTicks(10, 70, 140);
			Iris.logger.warn("Incompatible pack for DH!");
			MinecraftClient.getInstance().player.sendMessage(Text.literal("This pack doesn't have DH support.").formatted(Formatting.BOLD, Formatting.RED), false);
			MinecraftClient.getInstance().player.sendMessage(Text.literal("Distant Horizons (DH) chunks won't show up. This isn't a bug, get another shader.").formatted(Formatting.RED), false);
		}
	}
}
