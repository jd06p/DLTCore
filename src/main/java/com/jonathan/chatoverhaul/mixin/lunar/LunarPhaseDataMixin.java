package com.jonathan.chatoverhaul.mixin.lunar;

import com.jonathan.chatoverhaul.event.LunarStartSound;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.mrbysco.lunar.LunarPhaseData", remap = false)
abstract class LunarPhaseDataMixin {
    // Both successful branches commit an event here. The regular-moon fallback
    // calls setDefaultMoon instead and never reaches either injection point.
    @Inject(method = "setRandomLunarEvent", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lcom/mrbysco/lunar/LunarPhaseData;setActiveEvent(Lcom/mrbysco/lunar/api/ILunarEvent;)V"),
            require = 2, allow = 2)
    private void dltcore$playSelectedLunarStart(Level level, CallbackInfo ci) {
        LunarStartSound.play(level);
    }
}
