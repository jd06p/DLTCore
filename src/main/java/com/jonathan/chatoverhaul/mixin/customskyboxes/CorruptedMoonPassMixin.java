package com.jonathan.chatoverhaul.mixin.customskyboxes;

import com.jonathan.chatoverhaul.client.WonderlandSkyboxes;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.FogType;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LevelRenderer.class, priority = 900)
abstract class CorruptedMoonPassMixin {
    @Shadow
    private boolean doesMobEffectBlockSky(Camera camera) {
        throw new AssertionError();
    }

    @ModifyArg(method = "renderSky", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderTexture(ILnet/minecraft/resources/ResourceLocation;)V"),
            index = 1)
    private ResourceLocation dltcore$replaceNativeMoon(ResourceLocation original) {
        return WonderlandSkyboxes.moonTexture(original);
    }

    // Stock CustomSkyboxes draws the Answer dome at HEAD, before Forge's sky fog setup.
    // Draw the moon after that dome but only if vanilla will skip its celestial pass.
    @Inject(method = "renderSky", at = @At(value = "INVOKE",
            target = "Ljava/lang/Runnable;run()V", shift = At.Shift.AFTER))
    private void dltcore$drawMoonWhenVanillaSkips(PoseStack pose, Matrix4f projection, float partialTick,
                                               Camera camera, boolean foggy, Runnable setupFog, CallbackInfo ci) {
        if (!WonderlandSkyboxes.hasCorruptedMoon()) return;
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;
        if (level == null || (!foggy && level.effects().skyType() == DimensionSpecialEffects.SkyType.NORMAL)
                || minecraft.gui.getBossOverlay().shouldCreateWorldFog()
                || doesMobEffectBlockSky(camera)) return;
        FogType fluid = camera.getFluidInCamera();
        if (fluid == FogType.LAVA || fluid == FogType.POWDER_SNOW) return;

        float orbit = level.getTimeOfDay(partialTick);
        // A fog-only sky has no horizon mesh to hide the far half of the orbit.
        if (orbit <= 0.25f || orbit >= 0.75f) return;
        var previousShader = RenderSystem.getShader();
        int previousTexture = RenderSystem.getShaderTexture(0);
        try {
            WonderlandSkyboxes.renderCorruptedMoon(pose.last().pose(), orbit, level.getMoonPhase());
        } finally {
            RenderSystem.setShader(() -> previousShader);
            RenderSystem.setShaderTexture(0, previousTexture);
        }
    }
}
