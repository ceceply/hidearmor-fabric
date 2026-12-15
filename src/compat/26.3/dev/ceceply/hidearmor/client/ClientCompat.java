package dev.ceceply.hidearmor.client;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Client calls whose signatures differ between Minecraft versions. This is the 26.3 variant. */
final class ClientCompat {
	private ClientCompat() {
	}

	static void blitSprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);
	}

	static void beforeExtract(Screen screen, Runnable action) {
		ScreenEvents.beforeExtract(screen).register((s, graphics, mouseX, mouseY, tickDelta) -> action.run());
	}
}
