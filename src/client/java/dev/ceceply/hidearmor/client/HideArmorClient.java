package dev.ceceply.hidearmor.client;

import dev.ceceply.hidearmor.ArmorStatePayload;
import dev.ceceply.hidearmor.ToggleArmorPayload;
import dev.ceceply.hidearmor.client.mixin.ContainerScreenAccessor;
import dev.ceceply.hidearmor.client.mixin.ScreenInvoker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

public class HideArmorClient implements ClientModInitializer {
	/** Button offset from the inventory's top-left: just right of the boot slot, at the bottom of the player preview. */
	private static final int BUTTON_X = 27;
	private static final int BUTTON_Y = 61;

	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(ArmorStatePayload.TYPE, (payload, context) -> ClientArmorState.set(payload.hidden()));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientArmorState.set(false));
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (!(screen instanceof InventoryScreen) || client.player == null) {
				return;
			}
			// Without the mod on the server there is nothing to talk to: no button.
			if (!ClientPlayNetworking.canSend(ToggleArmorPayload.TYPE)) {
				return;
			}
			ArmorToggleButton button = new ArmorToggleButton(0, 0, client.player);
			ScreenInvoker access = (ScreenInvoker) screen;
			access.hidearmor$addRenderableWidget(button);
			// Make the button first in click order. Newer versions add slot-group widgets whose bounds cover the
			// button's spot, and the screen hands the click to the first child under the cursor.
			access.hidearmor$children().remove(button);
			access.hidearmor$children().addFirst(button);
			ClientCompat.beforeExtract(screen, () -> {
				ContainerScreenAccessor geometry = (ContainerScreenAccessor) screen;
				button.setPosition(geometry.hidearmor$leftPos() + BUTTON_X, geometry.hidearmor$topPos() + BUTTON_Y);
				button.refresh();
			});
		});
	}
}
