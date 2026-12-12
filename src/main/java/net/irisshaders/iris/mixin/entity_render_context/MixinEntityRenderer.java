package net.irisshaders.iris.mixin.entity_render_context;

import it.unimi.dsi.fastutil.objects.Object2IntFunction;
import net.irisshaders.iris.shaderpack.materialmap.NamespacedId;
import net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings;
import net.irisshaders.iris.uniforms.CapturedRenderingState;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public class MixinEntityRenderer<T extends Entity> {
	@Unique
	private static final NamespacedId NAME_TAG_ID = new NamespacedId("minecraft", "name_tag");

	@Unique
	private int lastId = -100;

	@Inject(method = "renderLabelIfPresent", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getNameLabelHeight()F"))
	private void setNameTagId(T entity, Text component, MatrixStack poseStack, VertexConsumerProvider multiBufferSource, int i, CallbackInfo ci) {
		Object2IntFunction<NamespacedId> entityIds = WorldRenderingSettings.INSTANCE.getEntityIds();

		if (entityIds == null) {
			return;
		}

		this.lastId = CapturedRenderingState.INSTANCE.getCurrentRenderedEntity();

		int intId = entityIds.applyAsInt(NAME_TAG_ID);

		CapturedRenderingState.INSTANCE.setCurrentEntity(intId);
	}

	@Inject(method = "renderLabelIfPresent", at = @At("RETURN"))
	private void resetId(T entity, Text component, MatrixStack poseStack, VertexConsumerProvider multiBufferSource, int i, CallbackInfo ci) {
		if (lastId != -100) {
			CapturedRenderingState.INSTANCE.setCurrentEntity(lastId);
			lastId = -100	;
		}
	}
}
