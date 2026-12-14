package com.jonathan.chatoverhaul.mixin;

import com.jonathan.chatoverhaul.client.WonderlandVegetationColors;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockColors.class)
abstract class WonderlandBlockColorsMixin {
    @Inject(method = "getColor(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;I)I",
            at = @At("HEAD"), cancellable = true)
    private void dltcore$fixedVegetationTint(BlockState state, BlockAndTintGetter view, BlockPos pos, int tintIndex,
                                            CallbackInfoReturnable<Integer> cir) {
        int color = WonderlandVegetationColors.fixedLeafColor(state, view, tintIndex);
        if (color != -1) cir.setReturnValue(color);
    }
}
