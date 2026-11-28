package com.jonathan.chatoverhaul.mixin.cpapi;

import com.jonathan.chatoverhaul.compat.PortalApiVisuals;
import net.kyrptonaught.customportalapi.mixin.client.ChunkRendererRegionAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.kyrptonaught.customportalapi.client.CustomPortalsModClient", remap = false)
abstract class PortalBlockColorMixin {
    @Inject(method = "lambda$onBlockColors$0", at = @At("HEAD"), cancellable = true)
    private static void dltcore$colorSurface(BlockState state, BlockAndTintGetter view, BlockPos pos,
                                             int tintIndex, CallbackInfoReturnable<Integer> cir) {
        if (pos == null || tintIndex != 4) {
            return;
        }

        Level level = null;
        if (view instanceof ChunkRendererRegionAccessor region) {
            level = region.getLevel();
        } else if (view instanceof EmbeddiumWorldSliceAccessor slice) {
            level = slice.dltcore$getWorld();
        } else if (view instanceof Level directLevel) {
            level = directLevel;
        }
        if (level != null) {
            int color = PortalApiVisuals.color(level, pos);
            if (color >= 0) {
                cir.setReturnValue(0xFF000000 | color);
            }
        }
    }
}
