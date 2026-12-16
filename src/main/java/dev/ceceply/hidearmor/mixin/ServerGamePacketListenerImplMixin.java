package dev.ceceply.hidearmor.mixin;

import dev.ceceply.hidearmor.HideArmorState;
import dev.ceceply.hidearmor.OwnerArmorView;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the invisible armor model, which only ever exists in what we send to a player, off real items. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
	@ModifyVariable(method = "handleSetCreativeModeSlot", at = @At("STORE"), ordinal = 0)
	private ItemStack hidearmor$restoreCreativeStack(ItemStack stack) {
		return OwnerArmorView.restore(stack);
	}

	@Shadow
	public ServerPlayer player;

	/**
	 * When an item is moved by hand the client predicts the result and reports it back. If that matches the real
	 * item the server sends nothing, so the client would keep its own, visible copy of armor it just put on. While
	 * armor is hidden, send the armor slots again after every inventory click.
	 */
	@Inject(method = "handleContainerClick", at = @At("RETURN"))
	private void hidearmor$resendArmorAfterClick(ServerboundContainerClickPacket packet, CallbackInfo ci) {
		if (packet.containerId() == 0 && HideArmorState.isHidden(this.player)) {
			HideArmorState.resendArmorSlots(this.player);
		}
	}
}
