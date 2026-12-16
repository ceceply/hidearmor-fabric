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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ArmorVisibilityTest {
	@BeforeAll
	static void bootstrap() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createWorldLookup()).forEach(DataComponentInitializers.PendingComponents::apply);
	}

	@AfterEach
	void resetConfig() {
		HideArmorConfig.set(HideArmorConfig.DEFAULT);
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

	@Test
	void elytraIsHideableOnlyInTheChestSlotAndOnlyWhenEnabled() {
		HideArmorConfig.set(new HideArmorConfig(true, false));
		assertTrue(ArmorVisibility.isHideableArmor(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA)));
		assertFalse(ArmorVisibility.isHideableArmor(EquipmentSlot.HEAD, new ItemStack(Items.ELYTRA)));
	}

	@Test
	void headItemsAreHideableOnlyInTheHeadSlotAndOnlyWhenEnabled() {
		HideArmorConfig.set(new HideArmorConfig(false, true));
		assertTrue(ArmorVisibility.isHideableArmor(EquipmentSlot.HEAD, new ItemStack(Items.ZOMBIE_HEAD)));
		assertTrue(ArmorVisibility.isHideableArmor(EquipmentSlot.HEAD, new ItemStack(Items.CARVED_PUMPKIN)));
		assertTrue(ArmorVisibility.isHideableArmor(EquipmentSlot.HEAD, new ItemStack(Items.STONE)));
		assertFalse(ArmorVisibility.isHideableArmor(EquipmentSlot.CHEST, new ItemStack(Items.ZOMBIE_HEAD)));
		assertFalse(ArmorVisibility.isHideableArmor(EquipmentSlot.HEAD, ItemStack.EMPTY));
	}

	@Test
	void eachOptionLeavesTheOtherCategoryAlone() {
		HideArmorConfig.set(new HideArmorConfig(true, false));
		assertFalse(ArmorVisibility.isHideableArmor(EquipmentSlot.HEAD, new ItemStack(Items.ZOMBIE_HEAD)));
		HideArmorConfig.set(new HideArmorConfig(false, true));
		assertFalse(ArmorVisibility.isHideableArmor(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA)));
	}

	@Test
	void realArmorIsHideableWhateverTheConfig() {
		for (HideArmorConfig config : new HideArmorConfig[] {HideArmorConfig.DEFAULT, new HideArmorConfig(true, true)}) {
			HideArmorConfig.set(config);
			assertTrue(ArmorVisibility.isHideableArmor(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE)));
			assertTrue(ArmorVisibility.isHideableArmor(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)));
		}
	}
}
