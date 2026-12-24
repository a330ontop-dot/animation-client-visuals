package com.elortbort;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.Supplier;

public class MenuScreen extends Screen {
	private int count;

	public MenuScreen() {
		super(Text.literal("Visuals"));
	}

	@Override
	protected void init() {
		Config c = AnimationClient.config;
		count = 0;
		option(() -> "Sky: " + c.sky, () -> c.sky = next(c.sky));
		option(() -> "Tint fog: " + onOff(c.tintFog), () -> c.tintFog = !c.tintFog);
		option(() -> "Time: " + c.time, () -> c.time = next(c.time));
		option(() -> "Hit particles: " + c.hitParticles, () -> c.hitParticles = next(c.hitParticles));
		option(() -> "Swing: " + c.swing, () -> c.swing = next(c.swing));
		option(() -> "Swing length: " + c.swingLength + "x", () -> c.swingLength = next(c.swingLength, 0.75f, 1f, 1.5f, 2f));
		option(() -> "Item size: " + c.itemScale + "x", () -> c.itemScale = next(c.itemScale, 0.6f, 0.8f, 1f, 1.2f));
		option(() -> "Item side: " + c.itemX, () -> c.itemX = next(c.itemX, -0.2f, -0.1f, 0f, 0.1f, 0.2f));
		option(() -> "Item height: " + c.itemY, () -> c.itemY = next(c.itemY, -0.2f, -0.1f, 0f, 0.1f, 0.2f));
		option(() -> "Smooth hotbar: " + onOff(c.smoothHotbar), () -> c.smoothHotbar = !c.smoothHotbar);
		addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
				.dimensions(width / 2 - 75, height / 6 + 5 * 24 + 8, 150, 20).build());
	}

	private void option(Supplier<String> label, Runnable change) {
		int x = width / 2 - 155 + (count % 2) * 160;
		int y = height / 6 + (count / 2) * 24;
		count++;
		addDrawableChild(ButtonWidget.builder(Text.literal(label.get()), b -> {
			change.run();
			b.setMessage(Text.literal(label.get()));
		}).dimensions(x, y, 150, 20).build());
	}

	@Override
	public void close() {
		AnimationClient.config.save();
		super.close();
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	private static String onOff(boolean b) {
		return b ? "ON" : "OFF";
	}

	private static <E extends Enum<E>> E next(E value) {
		E[] all = value.getDeclaringClass().getEnumConstants();
		return all[(value.ordinal() + 1) % all.length];
	}

	private static float next(float value, float... options) {
		for (float option : options) {
			if (option > value) return option;
		}
		return options[0];
	}
}
