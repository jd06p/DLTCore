package com.jonathan.chatoverhaul.mixin.cpapi;

import com.jonathan.chatoverhaul.compat.PortalApiVisuals;
import com.jonathan.chatoverhaul.compat.PortalVisuals;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.kyrptonaught.customportalapi.util.CustomTeleporter", remap = false)
abstract class PortalTravelMixin {
    @Inject(method = "TPToDim", at = @At("RETURN"))
    private static void dltcore$confirmTravel(Level source, Entity entity, Block frame, BlockPos pos, CallbackInfo ci) {
        PortalVisuals.confirmTravel(source, entity, PortalApiVisuals.color(frame));
    }
}
