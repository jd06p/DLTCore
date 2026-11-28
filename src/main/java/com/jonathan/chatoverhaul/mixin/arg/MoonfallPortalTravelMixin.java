package com.jonathan.chatoverhaul.mixin.arg;

import com.jonathan.chatoverhaul.compat.PortalVisuals;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.mcreator.minecraftalphaargmod.block.MoonfalldimensionPortalBlock", remap = false)
abstract class MoonfallPortalTravelMixin {
    @Inject(method = {"m_7892_", "entityInside"}, at = @At("RETURN"))
    private void dltcore$confirmTravel(net.minecraft.world.level.block.state.BlockState state, Level source,
                                       BlockPos pos, Entity entity, CallbackInfo ci) {
        PortalVisuals.confirmTravel(source, entity, PortalVisuals.MOONFALL);
    }
}
