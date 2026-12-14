package com.jonathan.chatoverhaul.mixin;

import com.jonathan.chatoverhaul.worldgen.AlphaVegetation;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BushBlock.class)
abstract class AlphaHydrangeaMixin {
    @Unique private static final ResourceLocation dltcore$hydrangea = new ResourceLocation("the_arg_container", "hydrangea");

    @Inject(method = "canSurvive", at = @At("RETURN"), cancellable = true)
    private void dltcore$alphaSoil(BlockState state, LevelReader world, BlockPos pos,
                                   CallbackInfoReturnable<Boolean> result) {
        if (result.getReturnValueZ() || !dltcore$hydrangea.equals(ForgeRegistries.BLOCKS.getKey(state.getBlock()))) return;
        Level level = world instanceof ServerLevelAccessor server ? server.getLevel() : world instanceof Level direct ? direct : null;
        if (level != null && AlphaVegetation.isAlpha(level) && AlphaVegetation.isAlphaGrass(world.getBlockState(pos.below()))) {
            result.setReturnValue(true);
        }
    }
}
