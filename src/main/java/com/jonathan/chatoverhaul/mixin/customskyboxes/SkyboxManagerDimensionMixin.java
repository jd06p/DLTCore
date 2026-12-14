package com.jonathan.chatoverhaul.mixin.customskyboxes;

import com.jonathan.chatoverhaul.client.WonderlandSkyboxes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Optional client compatibility with Custom Skyboxes 1.0.4.2.
 * Its renderer gets active and fading sky layers through these manager methods,
 * so filtering here leaves its normal Overworld render/animation code intact.
 */
@Pseudo
@Mixin(targets = "org.cotii.customskyboxes.client.sky.SkyboxManager", remap = false)
public abstract class SkyboxManagerDimensionMixin {

    @Inject(method = "resolveLayer", at = @At("HEAD"), cancellable = true, remap = false)
    private void dltcore$resolveDimensionLayer(@Coerce Object type, int layer,
                                             CallbackInfoReturnable<Object> cir) {
        if (WonderlandSkyboxes.outsideOverworld()) {
            cir.setReturnValue(layer == 1 ? WonderlandSkyboxes.dimensionEntry(type) : null);
        }
    }

    @Inject(
            method = "getFadingOut(Lorg/cotii/customskyboxes/client/sky/SkyboxType;)Lorg/cotii/customskyboxes/client/sky/SkyboxManager$FadingOut;",
            at = @At("HEAD"), cancellable = true, remap = false
    )
    private void dltcore$hideFadingOverride(@Coerce Object type,
                                            CallbackInfoReturnable<Object> cir) {
        if (WonderlandSkyboxes.outsideOverworld()) cir.setReturnValue(null);
    }

    @Inject(
            method = "getFadingOut(Lorg/cotii/customskyboxes/client/sky/SkyboxType;I)Lorg/cotii/customskyboxes/client/sky/SkyboxManager$FadingOut;",
            at = @At("HEAD"), cancellable = true, remap = false
    )
    private void dltcore$hideFadingLayer(@Coerce Object type, int layer,
                                         CallbackInfoReturnable<Object> cir) {
        if (WonderlandSkyboxes.outsideOverworld()) cir.setReturnValue(null);
    }
}
