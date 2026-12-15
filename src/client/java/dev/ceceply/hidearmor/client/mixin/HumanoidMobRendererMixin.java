package dev.ceceply.hidearmor.client.mixin;

import dev.ceceply.hidearmor.ArmorVisibility;
import dev.ceceply.hidearmor.client.ClientArmorState;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hides the local player's own armor. Other players are already stripped by the server, so this only ever
 * applies to the local player.
 */
@Mixin(HumanoidMobRenderer.class)
public abstract class HumanoidMobRendererMixin {
	@Inject(method = "getEquipmentIfRenderable", at = @At("RETURN"), cancellable = true)
	private static void hidearmor$hideOwnArmor(LivingEntity entity, EquipmentSlot slot, CallbackInfoReturnable<ItemStack> cir) {
		if (ClientArmorState.hidesArmorOf(entity) && ArmorVisibility.isHideableArmor(slot, cir.getReturnValue())) {
			cir.setReturnValue(ItemStack.EMPTY);
		}
	}
}
