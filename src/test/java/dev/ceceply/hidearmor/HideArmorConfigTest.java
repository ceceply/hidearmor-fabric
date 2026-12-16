package dev.ceceply.hidearmor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HideArmorConfigTest {
	@Test
	void everythingExceptRealArmorIsOffByDefault() {
		assertFalse(HideArmorConfig.DEFAULT.hideElytra());
		assertFalse(HideArmorConfig.DEFAULT.hideHeadItems());
	}

	@Test
	void readsEachOptionIndependently() {
		HideArmorConfig config = HideArmorConfig.parse("{\"hideElytra\": true}");
		assertTrue(config.hideElytra());
		assertFalse(config.hideHeadItems());
		assertEquals(new HideArmorConfig(false, true), HideArmorConfig.parse("{\"hideHeadItems\": true}"));
	}

	@Test
	void missingEmptyOrBrokenInputFallsBackToDefaults() {
		assertEquals(HideArmorConfig.DEFAULT, HideArmorConfig.parse("{}"));
		assertEquals(HideArmorConfig.DEFAULT, HideArmorConfig.parse(""));
		assertEquals(HideArmorConfig.DEFAULT, HideArmorConfig.parse("not json {"));
		assertEquals(HideArmorConfig.DEFAULT, HideArmorConfig.parse("[1, 2]"));
	}

	@Test
	void wrongTypedValueKeepsThatOptionOffButKeepsTheOthers() {
		HideArmorConfig config = HideArmorConfig.parse("{\"hideElytra\": \"yes\", \"hideHeadItems\": true}");
		assertFalse(config.hideElytra());
		assertTrue(config.hideHeadItems());
	}

	@Test
	void loadWritesADefaultFileWhenMissingAndReadsItBack(@TempDir Path dir) throws Exception {
		Path file = dir.resolve("config").resolve("hide-armor.json");
		assertEquals(HideArmorConfig.DEFAULT, HideArmorConfig.load(file));
		assertTrue(Files.exists(file), "a default file should be written so admins can find the options");
		String text = Files.readString(file);
		assertTrue(text.contains("hideElytra") && text.contains("hideHeadItems"));

		Files.writeString(file, "{\"hideElytra\": true, \"hideHeadItems\": true}");
		assertEquals(new HideArmorConfig(true, true), HideArmorConfig.load(file));
	}
}
