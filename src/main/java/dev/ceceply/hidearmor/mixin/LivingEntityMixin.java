package dev.ceceply.hidearmor.mixin;

import com.mojang.datafixers.util.Pair;
import dev.ceceply.hidearmor.EquipmentFilter;
import java.util.List;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Equipment sent to viewers when a worn item changes. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@ModifyArg(
		method = "updatePlayersWithNewEquipment",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ClientboundSetEquipmentPacket;<init>(ILjava/util/List;)V"),
		index = 1)
	private List<Pair<EquipmentSlot, ItemStack>> hidearmor$filterChangedEquipment(List<Pair<EquipmentSlot, ItemStack>> slots) {
		return EquipmentFilter.filter((LivingEntity) (Object) this, slots);
	}
}
