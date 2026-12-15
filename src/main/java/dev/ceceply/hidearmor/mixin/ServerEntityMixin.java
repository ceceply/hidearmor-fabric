package dev.ceceply.hidearmor.mixin;

import com.mojang.datafixers.util.Pair;
import dev.ceceply.hidearmor.EquipmentFilter;
import java.util.List;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Equipment sent when a viewer starts tracking an entity. */
@Mixin(ServerEntity.class)
public abstract class ServerEntityMixin {
	@Shadow
	@org.spongepowered.asm.mixin.Final
	private Entity entity;

	@ModifyArg(
		method = "sendPairingData",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ClientboundSetEquipmentPacket;<init>(ILjava/util/List;)V"),
		index = 1)
	private List<Pair<EquipmentSlot, ItemStack>> hidearmor$filterPairingEquipment(List<Pair<EquipmentSlot, ItemStack>> slots) {
		return EquipmentFilter.filter(this.entity, slots);
	}
}
