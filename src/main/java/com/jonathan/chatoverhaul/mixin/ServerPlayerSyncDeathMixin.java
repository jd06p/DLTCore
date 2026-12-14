package com.jonathan.chatoverhaul.mixin;

import com.jonathan.chatoverhaul.event.SyncShellRecovery;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Run ahead of Sync's cancellable HEAD injection, before drops or transfer selection.
@Mixin(value = ServerPlayer.class, priority = 900)
public abstract class ServerPlayerSyncDeathMixin {
    @Inject(method = "die", at = @At("HEAD"))
    private void dltcore$validateDeathTargets(DamageSource source, CallbackInfo ci) {
        if (ModList.get().isLoaded("sync")) {
            SyncShellRecovery.validate((ServerPlayer) (Object) this);
        }
    }
}
