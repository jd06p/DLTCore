package com.jonathan.chatoverhaul.mixin.customskyboxes;

import com.jonathan.chatoverhaul.client.WonderlandSkyboxes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "org.cotii.customskyboxes.client.sky.SkyDomeRenderer", remap = false)
abstract class CorruptedMoonCelestialMixin {
    // Stock celestial mode hides both native bodies. Keep the sun and let the
    // native moon quad use our atlas whenever the vanilla pass is available.
    @Inject(method = "hasCelestialOverride", at = @At("HEAD"), cancellable = true)
    private static void dltcore$preserveNativeCelestialPass(CallbackInfoReturnable<Boolean> cir) {
        if (WonderlandSkyboxes.hasCorruptedMoon()) cir.setReturnValue(false);
    }
}
