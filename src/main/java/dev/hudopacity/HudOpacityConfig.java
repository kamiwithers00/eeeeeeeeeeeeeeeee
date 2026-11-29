package dev.hudopacity;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Stores the opacity value in config/hudopacity.json. */
public final class HudOpacityConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** 0.0 = invisible HUD, 1.0 = vanilla. */
	public static volatile float opacity = 1.0f;

	private HudOpacityConfig() {}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("hudopacity.json");
	}

	public static void load() {
		Path file = file();
		if (!Files.exists(file)) {
			save();
			return;
		}
		try {
			JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
			if (json.has("opacity")) {
				opacity = clamp(json.get("opacity").getAsFloat());
			}
		} catch (Exception e) {
			HudOpacityClient.LOGGER.warn("Could not read {}, using defaults", file, e);
			opacity = 1.0f;
		}
	}

	public static void save() {
		JsonObject json = new JsonObject();
		json.addProperty("opacity", opacity);
		try {
			Files.createDirectories(file().getParent());
			Files.writeString(file(), GSON.toJson(json));
		} catch (IOException e) {
			HudOpacityClient.LOGGER.warn("Could not write {}", file(), e);
		}
	}

	public static float clamp(float v) {
		return Math.max(0.0f, Math.min(1.0f, v));
	}
}
