package com.jonathan.chatoverhaul.mixin.rus;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.mcreator.interpritation.procedures.EmptyOnTickUpdateProcedure", remap = false)
abstract class RusEmptyBombMixin {
    @Unique private static final ResourceLocation dltcore$EMPTY = new ResourceLocation("thebrokenscript", "empty");

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void dltcore$defuseExistingBomb(LevelAccessor level, double x, double y, double z, CallbackInfo ci) {
        BlockPos pos = BlockPos.containing(x, y, z);
        if (!level.isClientSide() && dltcore$EMPTY.equals(ForgeRegistries.BLOCKS.getKey(level.getBlockState(pos).getBlock()))) {
            level.removeBlock(pos, false);
        }
        ci.cancel();
    }
}
