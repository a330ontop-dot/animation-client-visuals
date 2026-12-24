package com.elortbort.mixin;

import com.elortbort.AnimationClient;
import com.elortbort.Config;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
	@Inject(method = "applyEquipOffset", at = @At("TAIL"))
	private void ac$viewmodel(MatrixStack matrices, Arm arm, float equipProgress, CallbackInfo ci) {
		Config c = AnimationClient.config;
		int side = arm == Arm.RIGHT ? 1 : -1;
		matrices.translate(side * c.itemX, c.itemY, 0f);
		matrices.scale(c.itemScale, c.itemScale, c.itemScale);
	}

	@Inject(method = "swingArm", at = @At("HEAD"), cancellable = true)
	private void ac$swing(float progress, MatrixStack matrices, int armX, Arm arm, CallbackInfo ci) {
		Config.Swing style = AnimationClient.config.swing;
		if (style == Config.Swing.VANILLA) return;

		int side = arm == Arm.RIGHT ? 1 : -1;
		float early = (float) MathHelper.sin(progress * progress * (float) Math.PI);
		float arc = (float) MathHelper.sin(MathHelper.sqrt(progress) * (float) Math.PI);

		switch (style) {
			case OLD_SCHOOL -> {
				matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * (45f - 20f * early)));
				matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * arc * -20f));
				matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(arc * -80f));
				matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -45f));
			}
			case SLASH -> {
				matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 45f));
				matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * arc * -60f));
				matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(arc * -40f));
				matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -45f));
			}
			case PUSH -> {
				matrices.translate(0f, 0f, -0.3f * arc);
				matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(arc * -20f));
			}
			case SPIN -> matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(progress * -360f));
			default -> { }
		}
		ci.cancel();
	}
}
