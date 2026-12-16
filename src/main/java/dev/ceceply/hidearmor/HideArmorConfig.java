package dev.ceceply.hidearmor;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Server options, read from {@code config/hide-armor.json}. By default only helmets, chestplates, leggings and boots
 * can be hidden; each option here lets the server allow one more kind of worn item.
 *
 * @param hideElytra     elytra can be hidden too
 * @param hideHeadItems  anything else worn on the head can be hidden: mob heads, carved pumpkins, and so on
 */
public record HideArmorConfig(boolean hideElytra, boolean hideHeadItems) {
	public static final HideArmorConfig DEFAULT = new HideArmorConfig(false, false);

	private static final Logger LOGGER = LoggerFactory.getLogger("hide-armor");
	private static volatile HideArmorConfig current = DEFAULT;

	public static HideArmorConfig current() {
		return current;
	}

	public static void set(HideArmorConfig config) {
		current = config;
	}

	/** Reads the options from JSON text. Anything missing or of the wrong type keeps its default. */
	public static HideArmorConfig parse(String json) {
		JsonElement root;
		try {
			root = JsonParser.parseString(json);
		} catch (RuntimeException e) {
			LOGGER.warn("hide-armor.json is not valid JSON, using the defaults: {}", e.getMessage());
			return DEFAULT;
		}
		if (!root.isJsonObject()) {
			return DEFAULT;
		}
		JsonObject object = root.getAsJsonObject();
		return new HideArmorConfig(
			readBoolean(object, "hideElytra", DEFAULT.hideElytra()),
			readBoolean(object, "hideHeadItems", DEFAULT.hideHeadItems()));
	}

	/** Loads {@code file}, writing a file with the defaults first if there is none. */
	public static HideArmorConfig load(Path file) {
		try {
			if (!Files.exists(file)) {
				Files.createDirectories(file.getParent());
				Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(DEFAULT) + System.lineSeparator());
				return DEFAULT;
			}
			return parse(Files.readString(file));
		} catch (IOException e) {
			LOGGER.warn("Could not read or write {}, using the defaults: {}", file, e.getMessage());
			return DEFAULT;
		}
	}

	private static boolean readBoolean(JsonObject object, String key, boolean fallback) {
		JsonElement value = object.get(key);
		if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
			return value.getAsBoolean();
		}
		if (value != null) {
			LOGGER.warn("hide-armor.json: \"{}\" must be true or false, keeping {}", key, fallback);
		}
		return fallback;
	}
}
