package dev.ceceply.hidearmor;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class HideArmorMod implements ModInitializer {
	public static final String MOD_ID = "hide-armor";

	@Override
	public void onInitialize() {
		// Read on the server only: a client that merely has the mod installed gets no config file.
		ServerLifecycleEvents.SERVER_STARTING.register(server ->
			HideArmorConfig.set(HideArmorConfig.load(FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + ".json"))));
		PayloadTypeRegistry.serverboundPlay().register(ToggleArmorPayload.TYPE, ToggleArmorPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(ArmorStatePayload.TYPE, ArmorStatePayload.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(ToggleArmorPayload.TYPE, (payload, context) -> toggle(context.player()));
		CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> dispatcher.register(
			Commands.literal("hidearmor").executes(context -> {
				// Plain text, not translation keys: players without this mod on their client can run it too.
				ToggleResult result = toggle(context.getSource().getPlayerOrException());
				switch (result) {
					case HIDDEN -> context.getSource().sendSuccess(() -> Component.literal("Your armor is now hidden."), false);
					case SHOWN -> context.getSource().sendSuccess(() -> Component.literal("Your armor is now visible."), false);
					case NO_ARMOR -> context.getSource().sendFailure(Component.literal("You are not wearing anything that can be hidden."));
				}
				return result == ToggleResult.NO_ARMOR ? 0 : 1;
			})));
		// The owner's client needs its own state on join and after respawn; toggles send it directly.
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> HideArmorState.syncToOwner(handler.getPlayer()));
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> HideArmorState.syncToOwner(newPlayer));
	}

	enum ToggleResult { HIDDEN, SHOWN, NO_ARMOR }

	/** Flips the flag. A visible-state player with no armor on cannot hide; a hidden one can always unhide. */
	static ToggleResult toggle(ServerPlayer player) {
		boolean hidden = HideArmorState.isHidden(player);
		if (!hidden && !ArmorVisibility.wearsHideableArmor(player)) {
			return ToggleResult.NO_ARMOR;
		}
		HideArmorState.setHidden(player, !hidden);
		HideArmorState.syncToOwner(player);
		HideArmorState.resendArmorSlots(player);
		EquipmentFilter.resendToViewers(player);
		return hidden ? ToggleResult.SHOWN : ToggleResult.HIDDEN;
	}
}
