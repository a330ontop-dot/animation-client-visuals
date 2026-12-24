package com.elortbort.mixin;

import com.elortbort.AnimationClient;
import com.elortbort.SkyTheme;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.state.SkyRenderState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public abstract class SkyRenderingMixin {
	@Inject(method = "updateRenderState", at = @At("TAIL"))
	private void ac$sky(ClientWorld world, float tickProgress, Camera camera, SkyRenderState state, CallbackInfo ci) {
		if (!AnimationClient.themed(world)) return;
		SkyTheme theme = AnimationClient.config.sky;
		state.skyColor = 0xFF000000 | theme.top();
		state.sunriseAndSunsetColor = (state.sunriseAndSunsetColor & 0xFF000000) | theme.horizon();
		state.starBrightness = Math.max(state.starBrightness, theme.stars);
	}
}
