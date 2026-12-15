package dev.ceceply.hidearmor;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.EquipmentAssets;

/** Decides which worn items count as armor that the toggle may hide. */
public final class ArmorVisibility {
	private ArmorVisibility() {
	}

	public static boolean isHideableSlot(EquipmentSlot slot) {
		return slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
	}

	/**
	 * True when the stack is drawn by the armor layer in this slot: it has an equippable component for the slot
	 * with an equipment asset, and is not the elytra (drawn by its own layer and left visible).
	 */
	public static boolean isHideableArmor(EquipmentSlot slot, ItemStack stack) {
		if (!isHideableSlot(slot) || stack.isEmpty()) {
			return false;
		}
		Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
		return equippable != null
			&& equippable.slot() == slot
			&& equippable.assetId().isPresent()
			&& !equippable.assetId().get().equals(EquipmentAssets.ELYTRA);
	}

	public static boolean wearsHideableArmor(Player player) {
		for (EquipmentSlot slot : EquipmentSlot.VALUES) {
			if (isHideableArmor(slot, player.getItemBySlot(slot))) {
				return true;
			}
		}
		return false;
	}
}
