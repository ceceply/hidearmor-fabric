package dev.ceceply.hidearmor.mixin;

import dev.ceceply.hidearmor.OwnerArmorView;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Keeps the invisible armor model, which only ever exists in what we send to a player, off real items. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
	@ModifyVariable(method = "handleSetCreativeModeSlot", at = @At("STORE"), ordinal = 0)
	private ItemStack hidearmor$restoreCreativeStack(ItemStack stack) {
		return OwnerArmorView.restore(stack);
	}
}
