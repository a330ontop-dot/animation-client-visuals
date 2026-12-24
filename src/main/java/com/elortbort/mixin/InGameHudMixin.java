package com.elortbort.mixin;

import com.elortbort.AnimationClient;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
	@Unique private float ac$slot;
	@Unique private long ac$last;

	@WrapOperation(method = "renderHotbar", require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V"))
	private void ac$glide(DrawContext context, RenderPipeline pipeline, Identifier sprite, int x, int y, int w, int h,
			Operation<Void> original) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (!AnimationClient.config.smoothHotbar || client.player == null
				|| !sprite.getPath().equals("hud/hotbar_selection")) {
			original.call(context, pipeline, sprite, x, y, w, h);
			return;
		}
		int target = client.player.getInventory().getSelectedSlot();
		long now = System.nanoTime();
		float seconds = Math.min((now - ac$last) / 1_000_000_000f, 1f);
		ac$last = now;
		ac$slot += (target - ac$slot) * (1f - (float) Math.exp(-18f * seconds));

		context.getMatrices().pushMatrix();
		context.getMatrices().translate((ac$slot - target) * 20f, 0f);
		original.call(context, pipeline, sprite, x, y, w, h);
		context.getMatrices().popMatrix();
	}
}
