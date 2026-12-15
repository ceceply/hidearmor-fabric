package dev.ceceply.hidearmor;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

/** Server to client: whether the receiving player's own armor is currently hidden. */
public record ArmorStatePayload(boolean hidden) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ArmorStatePayload> TYPE =
		new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(HideArmorMod.MOD_ID, "state"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ArmorStatePayload> STREAM_CODEC =
		StreamCodec.composite(ByteBufCodecs.BOOL, ArmorStatePayload::hidden, ArmorStatePayload::new);

	@Override
	public CustomPacketPayload.@NonNull Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
