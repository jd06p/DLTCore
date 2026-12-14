package com.jonathan.chatoverhaul.mixin.rus;

import net.minecraft.core.NonNullList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "net.mcreator.interpritation.procedures.DeceiverOnInitialEntitySpawnProcedure", remap = false)
abstract class RusDeceiverEquipmentMixin {
    @Redirect(method = "execute", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/core/NonNullList;set(ILjava/lang/Object;)Ljava/lang/Object;"))
    private static Object dltcore$keepPlayerArmor(NonNullList<?> armor, int slot, Object replacement) {
        return armor.get(slot);
    }

    @Redirect(method = "execute", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;m_8061_(Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/item/ItemStack;)V"))
    private static void dltcore$keepPlayerEquipment(LivingEntity entity, EquipmentSlot slot, ItemStack replacement) {
        if (!(entity instanceof Player)) entity.setItemSlot(slot, replacement);
    }

    @Redirect(method = "execute", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;m_21008_(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;)V"))
    private static void dltcore$keepPlayerHeldItem(LivingEntity entity, InteractionHand hand, ItemStack replacement) {
        if (!(entity instanceof Player)) entity.setItemInHand(hand, replacement);
    }
}
