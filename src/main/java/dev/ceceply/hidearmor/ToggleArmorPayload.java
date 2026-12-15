package dev.ceceply.hidearmor;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client to server: flip my armor-hidden flag. Carries no data. */
public record ToggleArmorPayload() implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ToggleArmorPayload> TYPE =
		new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(HideArmorMod.MOD_ID, "toggle"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ToggleArmorPayload> STREAM_CODEC = StreamCodec.unit(new ToggleArmorPayload());

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
