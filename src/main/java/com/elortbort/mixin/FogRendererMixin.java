package com.elortbort.mixin;

import com.elortbort.AnimationClient;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
	@Inject(method = "getFogColor", at = @At("RETURN"))
	private void ac$fog(Camera camera, float tickProgress, ClientWorld world, int viewDistance, float skyDarkness,
			CallbackInfoReturnable<Vector4f> cir) {
		if (!AnimationClient.config.tintFog || !AnimationClient.themed(world)) return;
		CameraSubmersionType in = camera.getSubmersionType();
		if (in == CameraSubmersionType.WATER || in == CameraSubmersionType.LAVA
				|| in == CameraSubmersionType.POWDER_SNOW) return;

		int rgb = AnimationClient.config.sky.horizon();
		Vector4f color = cir.getReturnValue();
		color.x += (((rgb >> 16) & 0xFF) / 255f - color.x) * 0.85f;
		color.y += (((rgb >> 8) & 0xFF) / 255f - color.y) * 0.85f;
		color.z += ((rgb & 0xFF) / 255f - color.z) * 0.85f;
	}
}
