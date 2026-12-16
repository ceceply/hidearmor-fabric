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
	 * True when the toggle may hide this worn item. Armor with its own model (helmets, chestplates, leggings,
	 * boots) always can. Elytra, and anything else worn on the head such as mob heads and carved pumpkins, can only
	 * be hidden when the server turns that on in {@link HideArmorConfig}.
	 */
	public static boolean isHideableArmor(EquipmentSlot slot, ItemStack stack) {
		if (!isHideableSlot(slot) || stack.isEmpty()) {
			return false;
		}
		Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
		if (equippable != null && equippable.slot() == slot && equippable.assetId().isPresent()) {
			if (equippable.assetId().get().equals(EquipmentAssets.ELYTRA)) {
				return HideArmorConfig.current().hideElytra();
			}
			return true;
		}
		return slot == EquipmentSlot.HEAD && HideArmorConfig.current().hideHeadItems();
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
