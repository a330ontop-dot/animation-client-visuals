package com.elortbort.mixin;

import com.elortbort.AnimationClient;
import com.elortbort.Config;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Client-side time changer. The server's real time is untouched. */
@Mixin(ClientWorld.class)
public abstract class ClientWorldMixin {
	@ModifyVariable(method = "setTime", at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private long ac$timeOfDay(long timeOfDay) {
		Config.Time time = AnimationClient.config.time;
		return time == Config.Time.OFF ? timeOfDay : time.ticks;
	}

	@ModifyVariable(method = "setTime", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private boolean ac$freeze(boolean shouldTick) {
		return AnimationClient.config.time == Config.Time.OFF && shouldTick;
	}
}
