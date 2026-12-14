package com.jonathan.chatoverhaul.mixin.rus;

import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.mcreator.interpritation.procedures.ChunkLifterOnInitialEntitySpawnProcedure", remap = false)
abstract class RusChunkLifterMixin {
    @Inject(method = "moveChunkUp", at = @At("HEAD"), cancellable = true)
    private static void dltcore$keepChunkInPlace(ServerLevel level, int chunkX, int chunkZ, int offset, CallbackInfo ci) {
        ci.cancel();
    }
}
