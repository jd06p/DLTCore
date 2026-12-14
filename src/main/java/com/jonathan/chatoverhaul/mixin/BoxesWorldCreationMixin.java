package com.jonathan.chatoverhaul.mixin;

import com.jonathan.chatoverhaul.client.BoxesOverlay;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreateWorldScreen.class)
abstract class BoxesWorldCreationMixin implements BoxesOverlay.WorldCreation {
    @Shadow public abstract WorldCreationUiState getUiState();

    @Unique private int dltcore$hardcoreTicks;
    @Unique private boolean dltcore$creatingWorld;

    @Inject(method = "init", at = @At("HEAD"))
    private void dltcore$resetCreationState(CallbackInfo ci) {
        dltcore$creatingWorld = false;
        dltcore$hardcoreTicks = 0;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void dltcore$tickHardcoreCorruption(CallbackInfo ci) {
        dltcore$hardcoreTicks = dltcore$hardcoreCorruptionTicks() == 0 ? 0 : dltcore$hardcoreTicks + 1;
    }

    @Inject(method = "onCreate", at = @At("HEAD"))
    private void dltcore$stopCorruptionBeforeCreation(CallbackInfo ci) {
        dltcore$creatingWorld = true;
    }

    @Override
    public int dltcore$hardcoreCorruptionTicks() {
        return !dltcore$creatingWorld && getUiState().isHardcore() ? Math.max(1, dltcore$hardcoreTicks) : 0;
    }
}
