package dev.ceceply.hidearmor;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** Per-player "armor hidden" flag. Saved with the player, copied on respawn, synced only to the owner. */
public final class HideArmorState {
	public static final AttachmentType<Boolean> HIDDEN = AttachmentRegistry.create(
		Identifier.fromNamespaceAndPath(HideArmorMod.MOD_ID, "hidden"),
		builder -> builder
			.initializer(() -> false)
			.persistent(Codec.BOOL)
			.copyOnDeath()
			.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.targetOnly()));

	private HideArmorState() {
	}

	public static boolean isHidden(Entity entity) {
		return entity.getAttachedOrElse(HIDDEN, false);
	}

	public static void setHidden(ServerPlayer player, boolean hidden) {
		player.setAttached(HIDDEN, hidden);
	}
}
