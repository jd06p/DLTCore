package com.jonathan.chatoverhaul.mixin.rus;

import net.mcreator.interpritation.init.ThebrokenscriptModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "net.mcreator.interpritation.procedures.DisruptionBlockAddedProcedure", remap = false)
abstract class RusDisruptionCleanupMixin {
    @Redirect(method = "lambda$execute$0", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/LevelAccessor;m_7731_(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private static boolean dltcore$preserveReplacementBlock(LevelAccessor level, BlockPos pos, BlockState next, int flags) {
        return level.getBlockState(pos).is(ThebrokenscriptModBlocks.DISRUPTION.get())
                && level.setBlock(pos, next, flags);
    }
}
