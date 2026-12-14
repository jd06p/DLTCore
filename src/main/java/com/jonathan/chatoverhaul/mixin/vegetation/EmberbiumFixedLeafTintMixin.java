package com.jonathan.chatoverhaul.mixin.vegetation;

import com.jonathan.chatoverhaul.client.WonderlandVegetationColors;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.model.color.DefaultColorProviders$VanillaAdapter", remap = false)
abstract class EmberbiumFixedLeafTintMixin {
    @Redirect(
            method = "getColors(Lme/jellysquid/mods/sodium/client/world/WorldSlice;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lme/jellysquid/mods/sodium/client/model/quad/ModelQuadView;[I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/color/block/BlockColor;m_92566_(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;I)I")
    )
    private int dltcore$terrainFixedLeafTint(BlockColor provider, BlockState state, BlockAndTintGetter view,
                                             BlockPos pos, int tintIndex) {
        int color = WonderlandVegetationColors.fixedLeafColor(state, view, tintIndex);
        return color != -1 ? color : provider.getColor(state, view, pos, tintIndex);
    }
}
