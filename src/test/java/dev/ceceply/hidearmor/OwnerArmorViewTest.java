package dev.ceceply.hidearmor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.EquipmentAssets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class OwnerArmorViewTest {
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

	private static boolean usesInvisibleModel(ItemStack stack) {
		var equippable = stack.get(DataComponents.EQUIPPABLE);
		return equippable != null && equippable.assetId().equals(java.util.Optional.of(OwnerArmorView.INVISIBLE_ASSET));
	}

	@Test
	void swapsModelButKeepsTheItem() {
		ItemStack chest = new ItemStack(Items.DIAMOND_CHESTPLATE);
		ItemStack shown = OwnerArmorView.hide(chest);
		assertTrue(usesInvisibleModel(shown));
		assertEquals(Items.DIAMOND_CHESTPLATE, shown.getItem());
		assertEquals(chest.getDamageValue(), shown.getDamageValue());
	}

	@Test
	void doesNotTouchTheRealStack() {
		ItemStack chest = new ItemStack(Items.DIAMOND_CHESTPLATE);
		OwnerArmorView.hide(chest);
		assertEquals(EquipmentAssets.DIAMOND, chest.get(DataComponents.EQUIPPABLE).assetId().get());
	}

	@Test
	void leavesElytraAndNonArmorAlone() {
		ItemStack elytra = new ItemStack(Items.ELYTRA);
		ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
		assertSame(elytra, OwnerArmorView.hide(elytra));
		assertSame(sword, OwnerArmorView.hide(sword));
		assertSame(ItemStack.EMPTY, OwnerArmorView.hide(ItemStack.EMPTY));
	}

	@Test
	void rewritesArmorSlotOfPlayerMenuOnly() {
		var armor = new ClientboundContainerSetSlotPacket(0, 1, 6, new ItemStack(Items.IRON_CHESTPLATE));
		assertTrue(usesInvisibleModel(((ClientboundContainerSetSlotPacket) OwnerArmorView.forOwner(armor)).getItem()));

		var hotbar = new ClientboundContainerSetSlotPacket(0, 1, 36, new ItemStack(Items.IRON_CHESTPLATE));
		assertSame(hotbar, OwnerArmorView.forOwner(hotbar));
		var otherMenu = new ClientboundContainerSetSlotPacket(3, 1, 6, new ItemStack(Items.IRON_CHESTPLATE));
		assertSame(otherMenu, OwnerArmorView.forOwner(otherMenu));
	}

	@Test
	void rewritesArmorSlotsOfPlayerInventoryUpdate() {
		var armor = new ClientboundSetPlayerInventoryPacket(38, new ItemStack(Items.IRON_CHESTPLATE));
		assertTrue(usesInvisibleModel(((ClientboundSetPlayerInventoryPacket) OwnerArmorView.forOwner(armor)).contents()));

		var main = new ClientboundSetPlayerInventoryPacket(5, new ItemStack(Items.IRON_CHESTPLATE));
		assertSame(main, OwnerArmorView.forOwner(main));
	}

	@Test
	void rewritesOnlyArmorEntriesOfFullMenuSync() {
		List<ItemStack> items = new ArrayList<>();
		for (int i = 0; i < 46; i++) {
			items.add(ItemStack.EMPTY);
		}
		items.set(5, new ItemStack(Items.DIAMOND_HELMET));
		items.set(8, new ItemStack(Items.DIAMOND_BOOTS));
		items.set(20, new ItemStack(Items.DIAMOND_CHESTPLATE)); // loose item in the main grid keeps its model
		ItemStack carried = new ItemStack(Items.DIAMOND_LEGGINGS);
		var packet = new ClientboundContainerSetContentPacket(0, 7, items, carried);

		var out = (ClientboundContainerSetContentPacket) OwnerArmorView.forOwner(packet);
		assertTrue(usesInvisibleModel(out.items().get(5)));
		assertTrue(usesInvisibleModel(out.items().get(8)));
		assertEquals(false, usesInvisibleModel(out.items().get(20)));
		assertSame(carried, out.carriedItem());
		assertEquals(7, out.stateId());
		assertEquals(46, out.items().size());
	}

	@Test
	void ignoresOtherPackets() {
		Packet<?> other = new ClientboundSetPlayerInventoryPacket(38, ItemStack.EMPTY);
		assertSame(other, OwnerArmorView.forOwner(other));
	}

	@Test
	void restoreUndoesTheSwapExactly() {
		ItemStack real = new ItemStack(Items.DIAMOND_CHESTPLATE);
		ItemStack back = OwnerArmorView.restore(OwnerArmorView.hide(real));
		assertEquals(EquipmentAssets.DIAMOND, back.get(DataComponents.EQUIPPABLE).assetId().get());
		assertTrue(ItemStack.matches(real, back), "a round trip must give back an identical stack");
	}

	@Test
	void restoreLeavesOrdinaryStacksAlone() {
		ItemStack chest = new ItemStack(Items.IRON_CHESTPLATE);
		ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
		assertSame(chest, OwnerArmorView.restore(chest));
		assertSame(sword, OwnerArmorView.restore(sword));
		assertSame(ItemStack.EMPTY, OwnerArmorView.restore(ItemStack.EMPTY));
	}

	@Test
	void swapsElytraAndPumpkinModelWhenTheServerEnablesThem() {
		HideArmorConfig.set(new HideArmorConfig(true, true));
		assertTrue(usesInvisibleModel(OwnerArmorView.hide(new ItemStack(Items.ELYTRA))));
		assertTrue(usesInvisibleModel(OwnerArmorView.hide(new ItemStack(Items.CARVED_PUMPKIN))));
	}

	@Test
	void restoreGivesBackTheOriginalElytra() {
		HideArmorConfig.set(new HideArmorConfig(true, true));
		ItemStack real = new ItemStack(Items.ELYTRA);
		assertTrue(ItemStack.matches(real, OwnerArmorView.restore(OwnerArmorView.hide(real))));
	}
}
