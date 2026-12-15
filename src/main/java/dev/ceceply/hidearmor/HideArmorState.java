package dev.ceceply.hidearmor;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** Per-player "armor hidden" flag. Saved with the player and copied on respawn. The owner's client learns it through {@link ArmorStatePayload}. */
public final class HideArmorState {
	public static final AttachmentType<Boolean> HIDDEN = AttachmentRegistry.create(
		Identifier.fromNamespaceAndPath(HideArmorMod.MOD_ID, "hidden"),
		builder -> builder
			.initializer(() -> false)
			.persistent(Codec.BOOL)
			.copyOnDeath());

	private HideArmorState() {
	}

	public static boolean isHidden(Entity entity) {
		return entity.getAttachedOrElse(HIDDEN, false);
	}

	public static void setHidden(ServerPlayer player, boolean hidden) {
		player.setAttached(HIDDEN, hidden);
	}

	/** Tells the player's own client the current state. */
	public static void syncToOwner(ServerPlayer player) {
		ServerPlayNetworking.send(player, new ArmorStatePayload(isHidden(player)));
	}
}
