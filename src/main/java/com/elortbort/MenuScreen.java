package com.elortbort;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class MenuScreen extends Screen {
	private static final int W = 320, H = 204, CW = 224;
	private static final int TEXT = 0xFFEAF2FF, MUTED = 0xFF7D8AA5;
	private static final String[] TABS = {"Sky", "Hands", "Extras"};
	private static int tab; // remembered between openings

	private record Zone(int x, int y, int w, int h, IntConsumer click) {}

	private final List<Zone> zones = new ArrayList<>();
	private final Map<String, Float> anim = new HashMap<>();
	private final long opened = System.nanoTime();
	private long lastFrame = opened;
	private float dt;
	private int mouseX, mouseY, accent, px, py, cx;
	private Runnable dragging;

	public MenuScreen() {
		super(Text.literal("Visuals"));
	}

	@Override
	public void renderBackground(DrawContext g, int mx, int my, float delta) {
		g.fill(0, 0, width, height, 0x55000000); // no blur, so sky changes preview live
	}

	@Override
	public void render(DrawContext g, int mx, int my, float delta) {
		Config c = AnimationClient.config;
		long now = System.nanoTime();
		dt = Math.min((now - lastFrame) / 1e9f, 0.1f);
		lastFrame = now;
		mouseX = mx;
		mouseY = my;
		if (dragging != null) dragging.run();
		zones.clear();

		int base = c.sky == SkyTheme.VANILLA ? 0x35E0FF : c.sky.horizon();
		accent = blend(base, 0xFFFFFF, 0.3f);
		px = (width - W) / 2;
		py = (height - H) / 2;
		cx = px + 86;

		float t = Math.min(1f, (now - opened) / 180_000_000f);
		float scale = 0.9f + 0.1f * (1f - (1f - t) * (1f - t) * (1f - t));
		g.getMatrices().pushMatrix();
		g.getMatrices().translate(width / 2f, height / 2f);
		g.getMatrices().scale(scale, scale);
		g.getMatrices().translate(-width / 2f, -height / 2f);

		// glow, border, body
		for (int i = 4; i >= 2; i--) chamfer(g, px - i, py - i, W + i * 2, H + i * 2, 10, argb(22, accent));
		chamfer(g, px - 1, py - 1, W + 2, H + 2, 10, argb(210, accent));
		chamfer(g, px, py, W, H, 10, 0xF2080B16);

		g.drawText(textRenderer, "Animation Client", px + 14, py + 11, TEXT, false);
		g.fill(px + 8, py + 28, px + W - 8, py + 29, argb(70, accent));
		int sweep = px + 8 + (int) ((System.currentTimeMillis() % 2600) / 2600f * (W - 56));
		g.fill(sweep, py + 28, sweep + 40, py + 29, argb(255, accent));

		// tabs with a sliding highlight
		int markY = Math.round(ease("tab", py + 38 + tab * 24));
		chamfer(g, px + 8, markY, 68, 20, 5, argb(55, accent));
		g.fill(px + 8, markY + 5, px + 10, markY + 15, argb(255, accent));
		for (int i = 0; i < TABS.length; i++) {
			int y = py + 38 + i * 24, index = i;
			g.drawText(textRenderer, TABS[i], px + 18, y + 6, i == tab ? TEXT : MUTED, false);
			zones.add(new Zone(px + 8, y, 68, 20, b -> tab = index));
		}

		if (tab == 0) {
			for (SkyTheme theme : SkyTheme.values()) card(g, theme);
			toggle(g, py + 130, "Tint fog", c.tintFog, () -> c.tintFog = !c.tintFog);
			select(g, py + 154, "Time", c.time, v -> c.time = v);
		} else if (tab == 1) {
			select(g, py + 38, "Swing style", c.swing, v -> c.swing = v);
			slider(g, py + 62, "Swing length", c.swingLength, 0.5f, 2f, 0.25f, v -> c.swingLength = v);
			slider(g, py + 86, "Item size", c.itemScale, 0.5f, 1.5f, 0.05f, v -> c.itemScale = v);
			slider(g, py + 110, "Item side", c.itemX, -0.3f, 0.3f, 0.05f, v -> c.itemX = v);
			slider(g, py + 134, "Item height", c.itemY, -0.3f, 0.3f, 0.05f, v -> c.itemY = v);
		} else {
			toggle(g, py + 38, "Smooth hotbar", c.smoothHotbar, () -> c.smoothHotbar = !c.smoothHotbar);
			select(g, py + 62, "Hit particles", c.hitParticles, v -> c.hitParticles = v);
		}

		g.drawText(textRenderer, "Esc saves and closes. Right-click goes back.", px + 14, py + H - 15, MUTED, false);
		g.getMatrices().popMatrix();
	}

	private void card(DrawContext g, SkyTheme theme) {
		int i = theme.ordinal();
		int x = cx + (i % 3) * 76, y = py + 38 + (i / 3) * 45, w = 72, h = 40;
		boolean vanilla = theme == SkyTheme.VANILLA;
		boolean selected = AnimationClient.config.sky == theme;
		int lift = Math.round(2 * ease("card" + i, over(x, y, w, h) ? 1 : 0));
		int top = y - lift;

		if (selected) g.fill(x - 2, top - 2, x + w + 2, top + h + 2, argb(255, accent));
		g.fillGradient(x, top, x + w, top + h,
				argb(255, vanilla ? 0x78A7FF : theme.top()), argb(255, vanilla ? 0xC0D8FF : theme.horizon()));
		if (theme.stars >= 0.4f) {
			int[][] stars = {{8, 6}, {21, 13}, {37, 5}, {50, 16}, {62, 8}, {30, 20}};
			for (int[] s : stars) g.fill(x + s[0], top + s[1], x + s[0] + 1, top + s[1] + 1, 0xCCFFFFFF);
		}
		g.fill(x, top + h - 13, x + w, top + h, 0x88000000);
		g.drawText(textRenderer, pretty(theme), x + 4, top + h - 10, TEXT, false);
		zones.add(new Zone(x, y, w, h, b -> AnimationClient.config.sky = theme));
	}

	private void row(DrawContext g, int y, String label) {
		float hover = ease(label, over(cx, y, CW, 20) ? 1 : 0);
		chamfer(g, cx, y, CW, 20, 5, argb(16 + (int) (26 * hover), 0xFFFFFF));
		g.fill(cx, y + 5, cx + 2, y + 15, argb((int) (255 * hover), accent));
		g.drawText(textRenderer, label, cx + 9, y + 6, TEXT, false);
	}

	private void toggle(DrawContext g, int y, String label, boolean on, Runnable flip) {
		row(g, y, label);
		float k = ease(label + "knob", on ? 1 : 0);
		int x = cx + CW - 34;
		chamfer(g, x, y + 5, 26, 10, 3, argb(255, blend(0x2A3147, accent, k * 0.6f)));
		int knob = x + 1 + Math.round(16 * k);
		chamfer(g, knob, y + 6, 8, 8, 2, on ? 0xFFFFFFFF : MUTED);
		zones.add(new Zone(cx, y, CW, 20, b -> flip.run()));
	}

	private <E extends Enum<E>> void select(DrawContext g, int y, String label, E value, Consumer<E> set) {
		row(g, y, label);
		String name = pretty(value);
		int mid = cx + CW - 60;
		g.drawText(textRenderer, name, mid - textRenderer.getWidth(name) / 2, y + 6, argb(255, accent), false);
		g.drawText(textRenderer, "<", mid - 50, y + 6, MUTED, false);
		g.drawText(textRenderer, ">", mid + 46, y + 6, MUTED, false);
		E[] all = value.getDeclaringClass().getEnumConstants();
		zones.add(new Zone(cx, y, CW, 20,
				b -> set.accept(all[Math.floorMod(value.ordinal() + (b == 1 ? -1 : 1), all.length)])));
	}

	private void slider(DrawContext g, int y, String label, float value, float min, float max, float step,
			Consumer<Float> set) {
		row(g, y, label);
		int x0 = cx + 86, x1 = cx + CW - 42;
		int fill = x0 + Math.round((x1 - x0) * Math.clamp((value - min) / (max - min), 0f, 1f));
		g.fill(x0, y + 9, x1, y + 11, 0xFF2A3147);
		g.fill(x0, y + 9, fill, y + 11, argb(255, accent));
		chamfer(g, fill - 3, y + 6, 7, 8, 2, 0xFFFFFFFF);
		g.drawText(textRenderer, String.format("%.2f", value), cx + CW - 32, y + 6, argb(255, accent), false);
		Runnable drag = () -> {
			float t = Math.clamp((mouseX - x0) / (float) (x1 - x0), 0f, 1f);
			float v = min + Math.round(t * (max - min) / step) * step;
			set.accept(Math.round(v * 100) / 100f);
		};
		zones.add(new Zone(x0 - 4, y, x1 - x0 + 8, 20, b -> {
			dragging = drag;
			drag.run();
		}));
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		for (Zone z : zones) {
			if (over(z.x, z.y, z.w, z.h)) {
				z.click.accept(click.button());
				return true;
			}
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseReleased(Click click) {
		dragging = null;
		return super.mouseReleased(click);
	}

	@Override
	public void removed() {
		AnimationClient.config.save();
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	private boolean over(int x, int y, int w, int h) {
		return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
	}

	/** Frame-rate independent glide toward a target value. */
	private float ease(String key, float target) {
		float v = anim.getOrDefault(key, target);
		v += (target - v) * (1f - (float) Math.exp(-16f * dt));
		anim.put(key, v);
		return v;
	}

	/** Rectangle with cut corners. */
	private static void chamfer(DrawContext g, int x, int y, int w, int h, int cut, int color) {
		for (int i = 0; i < cut; i++) {
			g.fill(x + cut - i, y + i, x + w - cut + i, y + i + 1, color);
			g.fill(x + cut - i, y + h - i - 1, x + w - cut + i, y + h - i, color);
		}
		g.fill(x, y + cut, x + w, y + h - cut, color);
	}

	private static int argb(int alpha, int rgb) {
		return (alpha << 24) | (rgb & 0xFFFFFF);
	}

	private static int blend(int a, int b, float t) {
		int out = 0;
		for (int shift = 0; shift <= 16; shift += 8) {
			int from = (a >> shift) & 0xFF, to = (b >> shift) & 0xFF;
			out |= Math.round(from + (to - from) * t) << shift;
		}
		return out;
	}

	private static String pretty(Enum<?> value) {
		String s = value.name().replace('_', ' ').toLowerCase();
		return Character.toUpperCase(s.charAt(0)) + s.substring(1);
	}
}
