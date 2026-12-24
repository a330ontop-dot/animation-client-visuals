package com.elortbort;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
	public enum Swing { VANILLA, OLD_SCHOOL, SLASH, PUSH, SPIN }

	public enum Time {
		OFF(-1), DAY(6000), SUNSET(12800), NIGHT(14500), MIDNIGHT(18000);
		public final long ticks;
		Time(long ticks) { this.ticks = ticks; }
	}

	public enum Particles {
		OFF(null), CRIT(ParticleTypes.CRIT), MAGIC(ParticleTypes.ENCHANTED_HIT), SPARKLE(ParticleTypes.END_ROD);
		public final ParticleEffect effect;
		Particles(ParticleEffect effect) { this.effect = effect; }
	}

	public SkyTheme sky = SkyTheme.AURORA;
	public boolean tintFog = true;
	public Time time = Time.OFF;
	public Swing swing = Swing.OLD_SCHOOL;
	public float swingLength = 1.5f;   // higher = slower swing animation
	public float itemScale = 0.8f;
	public float itemX = 0f;
	public float itemY = 0f;
	public boolean smoothHotbar = true;
	public Particles hitParticles = Particles.MAGIC;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("animation-client.json");
	}

	public static Config load() {
		try {
			if (Files.exists(path())) {
				Config c = GSON.fromJson(Files.readString(path()), Config.class);
				if (c != null) return c;
			}
		} catch (Exception e) {
			// unreadable config: fall back to defaults
		}
		return new Config();
	}

	public void save() {
		try {
			Files.writeString(path(), GSON.toJson(this));
		} catch (IOException ignored) {
		}
	}
}
