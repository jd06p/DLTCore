package com.jonathan.chatoverhaul.mixin.customskyboxes;

import com.jonathan.chatoverhaul.client.WonderlandSkyboxes;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "org.cotii.customskyboxes.client.sky.SkyEffects", remap = false)
abstract class SkyEffectsDimensionMixin {
    @Shadow @Final private static Map<?, ?> FRAMES;
    @Unique private static final Map<Object, Object> dltcore$wonderlandFrames = new HashMap<>();

    @Shadow
    private static long currentTick() {
        throw new AssertionError();
    }

    @Inject(method = "frame", at = @At("HEAD"), cancellable = true)
    private static void dltcore$keepDimensionSkyStatic(@Coerce Object type, CallbackInfoReturnable<Object> cir) {
        if (WonderlandSkyboxes.isSky(type) && WonderlandSkyboxes.inStaticSkyDimension()) cir.setReturnValue(null);
    }

    // Use the native frame builder and sampler with only Wonderland's own rotations.
    @ModifyVariable(method = "frame", at = @At("STORE"), ordinal = 0)
    private static List<?> dltcore$selectRotations(List<?> original, @Coerce Object type) {
        return WonderlandSkyboxes.inWonderland() ? WonderlandSkyboxes.prepareRotation(type, currentTick()) : original;
    }

    @Inject(method = "running", at = @At("HEAD"), cancellable = true)
    private static void dltcore$selectSamples(@Coerce Object type, CallbackInfoReturnable<List<?>> cir) {
        if (WonderlandSkyboxes.inWonderland()) cir.setReturnValue(WonderlandSkyboxes.rotationSamples(type));
    }

    @Inject(method = "live", at = @At("HEAD"), cancellable = true)
    private static void dltcore$isolateMoonEffects(@Coerce Object type, CallbackInfoReturnable<List<?>> cir) {
        if (WonderlandSkyboxes.isMoon(type) && WonderlandSkyboxes.hasCorruptedMoon()) {
            cir.setReturnValue(List.of());
        }
    }

    @Redirect(method = "frame", at = @At(value = "FIELD",
            target = "Lorg/cotii/customskyboxes/client/sky/SkyEffects;FRAMES:Ljava/util/Map;"), require = 2)
    private static Map<?, ?> dltcore$selectFrameCache() {
        return WonderlandSkyboxes.inWonderland() ? dltcore$wonderlandFrames : FRAMES;
    }
}
