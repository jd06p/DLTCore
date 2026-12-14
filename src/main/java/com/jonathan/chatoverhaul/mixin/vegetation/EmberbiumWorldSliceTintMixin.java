package com.jonathan.chatoverhaul.mixin.vegetation;

import com.jonathan.chatoverhaul.client.WonderlandVegetationColors;
import net.minecraft.world.level.BlockAndTintGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.world.WorldSlice", remap = false)
abstract class EmberbiumWorldSliceTintMixin {
    @Inject(method = "getColor(Lme/jellysquid/mods/sodium/client/world/biome/BiomeColorSource;III)I",
            at = @At("HEAD"), cancellable = true)
    private void dltcore$terrainVegetationTint(@Coerce Object source, int x, int y, int z,
                                               CallbackInfoReturnable<Integer> cir) {
        String channel = ((Enum<?>) source).name();
        if ("GRASS".equals(channel) || "FOLIAGE".equals(channel)) {
            int color = WonderlandVegetationColors.color((BlockAndTintGetter) (Object) this);
            if (color != -1) cir.setReturnValue(color);
        }
    }
}
