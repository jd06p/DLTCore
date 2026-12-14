package com.jonathan.chatoverhaul.mixin.rus;

import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.mcreator.interpritation.procedures.NothingiswatchingchasePriObnovlieniiTikaSushchnostiProcedure", remap = false)
abstract class NothingiswatchingAllayCleanupMixin {
    // Broken Script 1.9.3 schedules Allay cleanup even if the Allay has already disappeared.
    @Inject(method = "lambda$execute$10(Lnet/minecraft/world/level/LevelAccessor;DDD)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void dltcore$guardMissingAllay(LevelAccessor level, double x, double y, double z, CallbackInfo ci) {
        if (level.getEntitiesOfClass(Allay.class, AABB.ofSize(new Vec3(x, y, z), 31, 31, 31)).isEmpty()) {
            ci.cancel();
        }
    }
}
