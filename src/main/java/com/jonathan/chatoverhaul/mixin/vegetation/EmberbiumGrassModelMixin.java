package com.jonathan.chatoverhaul.mixin.vegetation;

import com.jonathan.chatoverhaul.client.WonderlandVegetationColors;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderContext", remap = false)
abstract class EmberbiumGrassModelMixin {
    @Unique private BlockAndTintGetter dltcore$renderView;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void dltcore$captureWorldSlice(@Coerce Object slice, CallbackInfo ci) {
        dltcore$renderView = (BlockAndTintGetter) slice;
    }

    @ModifyVariable(method = "update", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private BakedModel dltcore$terrainGrassModel(BakedModel original, BlockPos pos, BlockPos origin, BlockState state) {
        return WonderlandVegetationColors.grassModel(original, state, dltcore$renderView);
    }
}
