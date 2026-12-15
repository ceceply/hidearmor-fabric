package dev.ceceply.hidearmor;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public class HideArmorMod implements ModInitializer {
	public static final String MOD_ID = "hide-armor";

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.serverboundPlay().register(ToggleArmorPayload.TYPE, ToggleArmorPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(ArmorStatePayload.TYPE, ArmorStatePayload.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(ToggleArmorPayload.TYPE, (payload, context) -> toggle(context.player()));
		// The owner's client needs its own state on join and after respawn; toggles send it directly.
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> HideArmorState.syncToOwner(handler.getPlayer()));
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> HideArmorState.syncToOwner(newPlayer));
	}

	/** Flips the flag. A visible-state player with no armor on cannot hide; a hidden one can always unhide. */
	static void toggle(ServerPlayer player) {
		boolean hidden = HideArmorState.isHidden(player);
		if (!hidden && !ArmorVisibility.wearsHideableArmor(player)) {
			return;
		}
		HideArmorState.setHidden(player, !hidden);
		HideArmorState.syncToOwner(player);
		EquipmentFilter.resendToViewers(player);
	}
}
