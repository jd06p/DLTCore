package com.jonathan.chatoverhaul.mixin.arg;

import com.jonathan.chatoverhaul.worldgen.HubSkyfireFeature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.mcreator.minecraftalphaargmod.world.features.SkyfireFeatureFeature", remap = false)
abstract class SkyfireFeatureMixin {
    @Inject(method = {"m_142674_", "place"}, at = @At("HEAD"), cancellable = true)
    private void dltcore$allowedDimensions(FeaturePlaceContext<?> context, CallbackInfoReturnable<Boolean> ci) {
        if (!HubSkyfireFeature.allowsSkyfire(context.level().getLevel())) {
            ci.setReturnValue(false);
        }
    }

    // ARG's global generation setting is off in the modpack. This single feature
    // is explicitly enabled in the Hub and Alpha, with the dimension guard above still in effect.
    @Redirect(method = {"m_142674_", "place"}, at = @At(value = "INVOKE",
            target = "Lnet/mcreator/minecraftalphaargmod/procedures/SkyfireFeatureAdditionalGenerationConditionProcedure;execute()Z"))
    private boolean dltcore$enableSkyfire(FeaturePlaceContext<?> context) {
        return HubSkyfireFeature.allowsSkyfire(context.level().getLevel());
    }
}
