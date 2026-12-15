package dev.ceceply.hidearmor;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Removes hidden armor from equipment sent to viewers. */
public final class EquipmentFilter {
	private EquipmentFilter() {
	}

	/** Returns a copy of {@code in} with every hideable armor stack replaced by an empty stack. */
	public static List<Pair<EquipmentSlot, ItemStack>> strip(List<Pair<EquipmentSlot, ItemStack>> in) {
		List<Pair<EquipmentSlot, ItemStack>> out = new ArrayList<>(in.size());
		for (Pair<EquipmentSlot, ItemStack> pair : in) {
			boolean hide = ArmorVisibility.isHideableArmor(pair.getFirst(), pair.getSecond());
			out.add(hide ? Pair.of(pair.getFirst(), ItemStack.EMPTY) : pair);
		}
		return out;
	}

	/** Used by the packet mixins: strips only when {@code holder} has its armor hidden. */
	public static List<Pair<EquipmentSlot, ItemStack>> filter(Entity holder, List<Pair<EquipmentSlot, ItemStack>> in) {
		return HideArmorState.isHidden(holder) ? strip(in) : in;
	}

	/** Sends the player's current (filtered) armor to everyone tracking them, so a toggle shows at once. */
	public static void resendToViewers(ServerPlayer player) {
		List<Pair<EquipmentSlot, ItemStack>> slots = new ArrayList<>();
		for (EquipmentSlot slot : EquipmentSlot.VALUES) {
			if (ArmorVisibility.isHideableSlot(slot)) {
				slots.add(Pair.of(slot, player.getItemBySlot(slot).copy()));
			}
		}
		ServerLevel level = (ServerLevel) player.level();
		level.getChunkSource().sendToTrackingPlayers(player, new ClientboundSetEquipmentPacket(player.getId(), filter(player, slots)));
	}
}
