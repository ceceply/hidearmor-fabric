package dev.ceceply.hidearmor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

/**
 * What a player whose armor is hidden is told about their own armor slots. A vanilla client draws the local player
 * from its own inventory, never from equipment packets, so the only way to hide it from a client without this mod
 * is to send the armor with a model that draws nothing. The real stacks on the server are never changed.
 *
 * <p>No resource pack is needed: a client that cannot find an equipment model draws no armor, so the model id below
 * is deliberately left undefined.
 */
public final class OwnerArmorView {
	public static final ResourceKey<EquipmentAsset> INVISIBLE_ASSET =
		ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(HideArmorMod.MOD_ID, "invisible"));

	private OwnerArmorView() {
	}

	/** The same stack with an invisible armor model, or the same instance when it is not hideable armor. */
	public static ItemStack hide(ItemStack stack) {
		if (stack.isEmpty()) {
			return stack;
		}
		Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
		if (equippable == null || !ArmorVisibility.isHideableArmor(equippable.slot(), stack)) {
			return stack;
		}
		ItemStack copy = stack.copy();
		copy.set(DataComponents.EQUIPPABLE, new Equippable(
			equippable.slot(), equippable.equipSound(), Optional.of(INVISIBLE_ASSET), equippable.cameraOverlay(),
			equippable.allowedEntities(), equippable.dispensable(), equippable.swappable(), equippable.damageOnHurt(),
			equippable.equipOnInteract(), equippable.canBeSheared(), equippable.shearingSound()));
		return copy;
	}

	/**
	 * Undoes {@link #hide}. A creative-mode client sends whole stacks back to the server, and the stack it holds for a
	 * hidden armor slot has the invisible model; that must never be stored on the real item.
	 */
	public static ItemStack restore(ItemStack stack) {
		if (stack.isEmpty()) {
			return stack;
		}
		Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
		if (equippable == null || !equippable.assetId().equals(Optional.of(INVISIBLE_ASSET))) {
			return stack;
		}
		ItemStack copy = stack.copy();
		Equippable original = stack.getItem().components().get(DataComponents.EQUIPPABLE);
		if (original != null) {
			copy.set(DataComponents.EQUIPPABLE, original);
		} else {
			copy.remove(DataComponents.EQUIPPABLE);
		}
		return copy;
	}

	/** The packet to send to a player with hidden armor in place of {@code packet}; unrelated packets pass through. */
	public static Packet<?> forOwner(Packet<?> packet) {
		if (packet instanceof ClientboundContainerSetSlotPacket slotPacket) {
			if (slotPacket.getContainerId() != 0 || !isMenuArmorSlot(slotPacket.getSlot())) {
				return packet;
			}
			ItemStack hidden = hide(slotPacket.getItem());
			return hidden == slotPacket.getItem() ? packet
				: new ClientboundContainerSetSlotPacket(0, slotPacket.getStateId(), slotPacket.getSlot(), hidden);
		}
		if (packet instanceof ClientboundSetPlayerInventoryPacket inventoryPacket) {
			if (!isInventoryArmorSlot(inventoryPacket.slot())) {
				return packet;
			}
			ItemStack hidden = hide(inventoryPacket.contents());
			return hidden == inventoryPacket.contents() ? packet : new ClientboundSetPlayerInventoryPacket(inventoryPacket.slot(), hidden);
		}
		if (packet instanceof ClientboundContainerSetContentPacket contentPacket && contentPacket.containerId() == 0) {
			List<ItemStack> items = new ArrayList<>(contentPacket.items());
			boolean changed = false;
			for (int slot = InventoryMenu.ARMOR_SLOT_START; slot < InventoryMenu.ARMOR_SLOT_END && slot < items.size(); slot++) {
				ItemStack hidden = hide(items.get(slot));
				if (hidden != items.get(slot)) {
					items.set(slot, hidden);
					changed = true;
				}
			}
			return changed
				? new ClientboundContainerSetContentPacket(0, contentPacket.stateId(), items, contentPacket.carriedItem())
				: packet;
		}
		return packet;
	}

	private static boolean isMenuArmorSlot(int slot) {
		return slot >= InventoryMenu.ARMOR_SLOT_START && slot < InventoryMenu.ARMOR_SLOT_END;
	}

	private static boolean isInventoryArmorSlot(int slot) {
		return slot >= Inventory.INVENTORY_SIZE && slot < Inventory.INVENTORY_SIZE + 4;
	}
}
