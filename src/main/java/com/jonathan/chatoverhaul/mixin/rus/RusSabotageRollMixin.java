package com.jonathan.chatoverhaul.mixin.rus;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = {
        "net.mcreator.interpritation.procedures.EventEngineProcedure",
        "net.mcreator.interpritation.procedures.ForcerandomeventProcedure"
}, remap = false)
abstract class RusSabotageRollMixin {
    @ModifyVariable(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
            at = @At(value = "STORE", ordinal = 1), index = 16, require = 0)
    private static double dltcore$filterAutomaticRoll(double roll) {
        return dltcore$withoutSabotage(roll);
    }

    @ModifyVariable(method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
            at = @At(value = "STORE", ordinal = 1), index = 14, require = 0)
    private static double dltcore$filterCommandRoll(double roll) {
        return dltcore$withoutSabotage(roll);
    }

    @Unique
    private static double dltcore$withoutSabotage(double roll) {
        // Bedrock, water, TNT, base water, ticking bomb, base replacement, lavacast, base lava.
        return switch ((int) roll) {
            case 17, 18, 19, 27, 33, 41, 52, 53 -> 0;
            default -> roll;
        };
    }
}
