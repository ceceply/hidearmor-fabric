package dev.ceceply.hidearmor.client;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

/** Client calls whose signatures differ between Minecraft versions. This is the 26.4 variant. */
final class ClientCompat {
	private ClientCompat() {
	}

	static void blitSprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
		graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, width, height);
	}

	static void beforeExtract(Screen screen, Runnable action) {
		ScreenEvents.beforeExtract(screen).register((s, graphics) -> action.run());
	}
}
