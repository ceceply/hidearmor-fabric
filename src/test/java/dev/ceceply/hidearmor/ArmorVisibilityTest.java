package dev.ceceply.hidearmor;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ArmorVisibilityTest {
	@BeforeAll
	static void bootstrap() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createWorldLookup()).forEach(DataComponentInitializers.PendingComponents::apply);
	}

	@Test
	void ironChestplateInChestIsHideable() {
		assertTrue(ArmorVisibility.isHideableArmor(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)));
	}

	@Test
	void allFourVanillaPiecesAreHideableInTheirSlots() {
		assertTrue(ArmorVisibility.isHideableArmor(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)));
		assertTrue(ArmorVisibility.isHideableArmor(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)));
		assertTrue(ArmorVisibility.isHideableArmor(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS)));
	}

	@Test
	void emptyStackIsNotHideable() {
		assertFalse(ArmorVisibility.isHideableArmor(EquipmentSlot.CHEST, ItemStack.EMPTY));
	}

	@Test
	void elytraInChestIsNotHideable() {
		assertFalse(ArmorVisibility.isHideableArmor(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA)));
	}

	@Test
	void carvedPumpkinInHeadIsNotHideable() {
		assertFalse(ArmorVisibility.isHideableArmor(EquipmentSlot.HEAD, new ItemStack(Items.CARVED_PUMPKIN)));
	}

	@Test
	void skullInHeadIsNotHideable() {
		assertFalse(ArmorVisibility.isHideableArmor(EquipmentSlot.HEAD, new ItemStack(Items.SKELETON_SKULL)));
	}

	@Test
	void armorStackInMainHandIsNotHideable() {
		assertFalse(ArmorVisibility.isHideableArmor(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_CHESTPLATE)));
	}

	@Test
	void armorStackInWrongArmorSlotIsNotHideable() {
		assertFalse(ArmorVisibility.isHideableArmor(EquipmentSlot.HEAD, new ItemStack(Items.IRON_CHESTPLATE)));
	}

	@Test
	void isHideableSlotRejectsHandsAndBody() {
		assertTrue(ArmorVisibility.isHideableSlot(EquipmentSlot.HEAD));
		assertTrue(ArmorVisibility.isHideableSlot(EquipmentSlot.FEET));
		assertFalse(ArmorVisibility.isHideableSlot(EquipmentSlot.MAINHAND));
		assertFalse(ArmorVisibility.isHideableSlot(EquipmentSlot.OFFHAND));
		assertFalse(ArmorVisibility.isHideableSlot(EquipmentSlot.BODY));
	}
}
