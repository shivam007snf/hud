package com.helditemhud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class HudConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("helditemhud.json");
	private static HudConfig instance = new HudConfig();

	public boolean enabled = true;
	public boolean showCount = true;
	public float scale = 1.0F;
	public int offsetX = 16;
	public int offsetY = 14;
	public int rotation = 0;

	public static HudConfig get() {
		return instance;
	}

	public static void load() {
		if (!Files.exists(FILE)) {
			return;
		}
		try {
			HudConfig loaded = GSON.fromJson(Files.readString(FILE), HudConfig.class);
			if (loaded != null) {
				instance = loaded;
			}
		} catch (IOException | RuntimeException e) {
			System.err.println("[Held Item HUD] Could not read config, using defaults: " + e);
		}
	}

	public static void save() {
		try {
			Files.writeString(FILE, GSON.toJson(instance));
		} catch (IOException e) {
			System.err.println("[Held Item HUD] Could not save config: " + e);
		}
	}

	public static void reset() {
		instance = new HudConfig();
	}
}
