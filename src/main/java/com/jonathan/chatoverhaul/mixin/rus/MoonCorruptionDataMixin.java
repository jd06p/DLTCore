package com.jonathan.chatoverhaul.mixin.rus;

import com.jonathan.chatoverhaul.event.RusMoonCorruption.StartState;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.mcreator.interpritation.network.ThebrokenscriptModVariables$MapVariables", remap = false)
abstract class MoonCorruptionDataMixin implements StartState {
    @Unique private static final String dltcore$STARTED = "dltcore_moon_corruption_started";
    @Unique private boolean dltcore$started;

    @Inject(method = "read", at = @At("TAIL"))
    private void dltcore$readStart(CompoundTag tag, CallbackInfo ci) {
        dltcore$started = tag.getBoolean(dltcore$STARTED);
    }

    @Inject(method = "m_7176_", at = @At("RETURN"))
    private void dltcore$saveStart(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        cir.getReturnValue().putBoolean(dltcore$STARTED, dltcore$started);
    }

    @Override
    public boolean dltcore$moonCorruptionStarted() {
        return dltcore$started;
    }

    @Override
    public void dltcore$markMoonCorruptionStarted() {
        dltcore$started = true;
    }
}
