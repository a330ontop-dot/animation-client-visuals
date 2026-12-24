package com.elortbort;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.lwjgl.glfw.GLFW;

public class AnimationClient implements ClientModInitializer {
	public static final String MOD_ID = "animation-client";
	public static Config config = Config.load();

	@Override
	public void onInitializeClient() {
		KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.animation-client.menu", GLFW.GLFW_KEY_RIGHT_SHIFT,
				KeyBinding.Category.create(Identifier.of(MOD_ID, "main"))));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (menu.wasPressed()) {
				if (client.currentScreen == null) client.setScreen(new MenuScreen());
			}
		});

		AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
			if (world instanceof ClientWorld && config.hitParticles.effect != null) {
				MinecraftClient.getInstance().particleManager.addEmitter(entity, config.hitParticles.effect);
			}
			return ActionResult.PASS; // cosmetic only, never changes the attack
		});
	}

	/** Custom sky applies only in the Overworld. */
	public static boolean themed(ClientWorld world) {
		return config.sky != SkyTheme.VANILLA && world.getRegistryKey() == World.OVERWORLD;
	}
}
