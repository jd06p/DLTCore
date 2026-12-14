package com.jonathan.chatoverhaul.mixin;

import com.jonathan.chatoverhaul.worldgen.AlphaSoil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ProtoChunk.class)
abstract class AlphaDirtMixin {
    // Tree providers and other features still write through ProtoChunk.
    @ModifyVariable(method = "setBlockState", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private BlockState dltcore$replaceAlphaDirt(BlockState state) {
        return AlphaSoil.replace((ProtoChunk) (Object) this, state);
    }
}
