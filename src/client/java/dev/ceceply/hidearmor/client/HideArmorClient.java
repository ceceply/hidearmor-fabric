package dev.ceceply.hidearmor.client;

import dev.ceceply.hidearmor.ToggleArmorPayload;
import dev.ceceply.hidearmor.client.mixin.ContainerScreenAccessor;
import dev.ceceply.hidearmor.client.mixin.ScreenInvoker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

public class HideArmorClient implements ClientModInitializer {
	/** Button offset from the inventory's top-left: just right of the boot slot, at the bottom of the player preview. */
	private static final int BUTTON_X = 27;
	private static final int BUTTON_Y = 61;

	@Override
	public void onInitializeClient() {
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (!(screen instanceof InventoryScreen) || client.player == null) {
				return;
			}
			// Without the mod on the server there is nothing to talk to: no button.
			if (!ClientPlayNetworking.canSend(ToggleArmorPayload.TYPE)) {
				return;
			}
			ArmorToggleButton button = new ArmorToggleButton(0, 0, client.player);
			((ScreenInvoker) screen).hidearmor$addRenderableWidget(button);
			ClientCompat.beforeExtract(screen, () -> {
				ContainerScreenAccessor geometry = (ContainerScreenAccessor) screen;
				button.setPosition(geometry.hidearmor$leftPos() + BUTTON_X, geometry.hidearmor$topPos() + BUTTON_Y);
				button.refresh();
			});
		});
	}
}
