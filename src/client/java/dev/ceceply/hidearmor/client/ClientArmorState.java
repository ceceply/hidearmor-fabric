package dev.ceceply.hidearmor.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

/** The local player's "armor hidden" flag, as last reported by the server. */
public final class ClientArmorState {
	private static volatile boolean hidden;

	private ClientArmorState() {
	}

	public static boolean isHidden() {
		return hidden;
	}

	public static void set(boolean value) {
		hidden = value;
	}

	/** True only for the local player while their armor is hidden. */
	public static boolean hidesArmorOf(Entity entity) {
		return hidden && entity == Minecraft.getInstance().player;
	}
}
