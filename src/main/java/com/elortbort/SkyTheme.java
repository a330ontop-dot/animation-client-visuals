package com.elortbort;

import net.minecraft.util.math.MathHelper;

/** Each theme drifts between two top colors and two horizon colors. */
public enum SkyTheme {
	VANILLA(0, 0, 0, 0, 0f),
	SUNSET(0x3B2A78, 0x6A2C91, 0xFF8A5C, 0xFF5F8F, 0.25f),
	AURORA(0x06122E, 0x0B2A40, 0x1FD7A0, 0x6A5CFF, 0.8f),
	GALAXY(0x07041A, 0x1B0B3A, 0x4B2A86, 0x1E3A8A, 1.0f),
	SYNTHWAVE(0x1A0B3D, 0x2D0F5E, 0xFF2E97, 0x00D4FF, 0.6f),
	RAINBOW(0, 0, 0, 0, 0.4f);

	private final int topA, topB, lowA, lowB;
	public final float stars;

	SkyTheme(int topA, int topB, int lowA, int lowB, float stars) {
		this.topA = topA;
		this.topB = topB;
		this.lowA = lowA;
		this.lowB = lowB;
		this.stars = stars;
	}

	public int top() {
		if (this == RAINBOW) return MathHelper.hsvToRgb(cycle(30000), 0.65f, 0.6f) & 0xFFFFFF;
		return mix(topA, topB);
	}

	public int horizon() {
		if (this == RAINBOW) return MathHelper.hsvToRgb((cycle(30000) + 0.18f) % 1f, 0.55f, 0.95f) & 0xFFFFFF;
		return mix(lowA, lowB);
	}

	private static float cycle(long millis) {
		return (System.currentTimeMillis() % millis) / (float) millis;
	}

	private static int mix(int a, int b) {
		float t = 0.5f + 0.5f * (float) Math.sin(cycle(12000) * Math.PI * 2);
		int out = 0;
		for (int shift = 0; shift <= 16; shift += 8) {
			int from = (a >> shift) & 0xFF, to = (b >> shift) & 0xFF;
			out |= Math.round(from + (to - from) * t) << shift;
		}
		return out;
	}
}
