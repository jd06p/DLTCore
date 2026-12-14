package com.jonathan.chatoverhaul.mixin;

import com.jonathan.chatoverhaul.client.WonderlandVegetationColors;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BiomeColors.class)
abstract class WonderlandBiomeColorsMixin {
    @Inject(method = "getAverageColor", at = @At("HEAD"), cancellable = true)
    private static void dltcore$vegetationTint(BlockAndTintGetter view, BlockPos pos, ColorResolver resolver,
                                               CallbackInfoReturnable<Integer> cir) {
        if (resolver == BiomeColors.GRASS_COLOR_RESOLVER || resolver == BiomeColors.FOLIAGE_COLOR_RESOLVER) {
            int color = WonderlandVegetationColors.color(view);
            if (color != -1) cir.setReturnValue(color);
        }
    }
}
