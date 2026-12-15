package dev.ceceply.hidearmor.mixin;

import dev.ceceply.hidearmor.HideArmorState;
import dev.ceceply.hidearmor.OwnerArmorView;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Every packet going to a player passes through here, so their own armor slots can be swapped for an invisible model. */
@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class ServerCommonPacketListenerImplMixin {
	@ModifyVariable(
		method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;)V",
		at = @At("HEAD"),
		argsOnly = true)
	private Packet<?> hidearmor$hideOwnArmorSlots(Packet<?> packet) {
		if ((Object) this instanceof ServerGamePacketListenerImpl game && HideArmorState.isHidden(game.player)) {
			return OwnerArmorView.forOwner(packet);
		}
		return packet;
	}
}
