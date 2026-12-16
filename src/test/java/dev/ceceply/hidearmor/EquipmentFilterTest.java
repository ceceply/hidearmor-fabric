package dev.ceceply.hidearmor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class EquipmentFilterTest {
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
	void stripsHideableArmorOnly() {
		var in = List.of(
			Pair.of(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)),
			Pair.of(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)),
			Pair.of(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD)));
		var out = EquipmentFilter.strip(in);
		assertEquals(3, out.size());
		assertTrue(out.get(0).getSecond().isEmpty());
		assertTrue(out.get(1).getSecond().isEmpty());
		assertEquals(Items.DIAMOND_SWORD, out.get(2).getSecond().getItem());
		assertEquals(EquipmentSlot.HEAD, out.get(0).getFirst());
	}

	@Test
	void leavesElytraAndSkullUntouched() {
		var in = List.of(
			Pair.of(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA)),
			Pair.of(EquipmentSlot.HEAD, new ItemStack(Items.SKELETON_SKULL)));
		var out = EquipmentFilter.strip(in);
		assertEquals(Items.ELYTRA, out.get(0).getSecond().getItem());
		assertEquals(Items.SKELETON_SKULL, out.get(1).getSecond().getItem());
	}

	@Test
	void emptyListStaysEmpty() {
		assertTrue(EquipmentFilter.strip(List.<Pair<EquipmentSlot, ItemStack>>of()).isEmpty());
	}

	@Test
	void doesNotMutateTheInputStacks() {
		ItemStack helmet = new ItemStack(Items.DIAMOND_HELMET);
		EquipmentFilter.strip(List.of(Pair.of(EquipmentSlot.HEAD, helmet)));
		assertSame(Items.DIAMOND_HELMET, helmet.getItem());
		assertEquals(1, helmet.getCount());
	}

	@Test
	void stripsElytraAndMobHeadsWhenTheServerEnablesThem() {
		HideArmorConfig.set(new HideArmorConfig(true, true));
		var out = EquipmentFilter.strip(List.of(
			Pair.of(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA)),
			Pair.of(EquipmentSlot.HEAD, new ItemStack(Items.ZOMBIE_HEAD)),
			Pair.of(EquipmentSlot.MAINHAND, new ItemStack(Items.ZOMBIE_HEAD))));
		assertTrue(out.get(0).getSecond().isEmpty());
		assertTrue(out.get(1).getSecond().isEmpty());
		assertEquals(Items.ZOMBIE_HEAD, out.get(2).getSecond().getItem(), "only the head slot counts as worn");
	}
}
