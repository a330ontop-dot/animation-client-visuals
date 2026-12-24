package com.elortbort.mixin;

import com.elortbort.AnimationClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Inject(method = "getHandSwingDuration", at = @At("RETURN"), cancellable = true)
	private void ac$swingLength(CallbackInfoReturnable<Integer> cir) {
		// your own arm only; attack cooldown is a separate timer and stays vanilla
		if ((Object) this != MinecraftClient.getInstance().player) return;
		cir.setReturnValue(Math.max(1, Math.round(cir.getReturnValueI() * AnimationClient.config.swingLength)));
	}
}
