package com.jonathan.chatoverhaul.mixin.rus;

import com.jonathan.chatoverhaul.client.RusMoonGlitchView;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Options.class)
abstract class MoonGlitchRenderDistanceMixin {
    @Inject(method = "getEffectiveRenderDistance", at = @At("HEAD"), cancellable = true)
    private void dltcore$limitMoonGlitchView(CallbackInfoReturnable<Integer> cir) {
        if (RusMoonGlitchView.isActive()) cir.setReturnValue(2);
    }
}
