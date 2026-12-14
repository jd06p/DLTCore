package com.jonathan.chatoverhaul.mixin.customskyboxes;

import com.jonathan.chatoverhaul.client.WonderlandSkyboxes;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.level.material.FogType;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
abstract class WonderlandSkyPassMixin {
    @Shadow
    private boolean doesMobEffectBlockSky(Camera camera) {
        throw new AssertionError();
    }

    // The dimension always reports foggy coordinates. Only bypass the sky-pass skip;
    // vanilla still receives its original fog setup callback and other visibility checks.
    @ModifyVariable(method = "renderSky", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private boolean dltcore$allowWonderlandSkyPass(boolean foggy) {
        if (foggy && WonderlandSkyboxes.hasEntries() && WonderlandSkyboxes.inWonderland()) {
            return Minecraft.getInstance().gui.getBossOverlay().shouldCreateWorldFog();
        }
        return foggy;
    }

    // Skylight skips the alternate dome hook. NONE and sky-pass fog both skip the normal one.
    @Inject(method = "renderSky", at = @At("HEAD"))
    private void dltcore$drawMoonfallDome(PoseStack pose, Matrix4f projection, float partialTick,
                                       Camera camera, boolean foggy, Runnable setupFog, CallbackInfo ci) {
        if (!WonderlandSkyboxes.hasMoonfallSky()) return;
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;
        if (!level.dimensionType().hasSkyLight()
                || (!foggy && level.effects().skyType() != DimensionSpecialEffects.SkyType.NONE)
                || minecraft.gui.getBossOverlay().shouldCreateWorldFog()
                || doesMobEffectBlockSky(camera)) return;
        FogType fluid = camera.getFluidInCamera();
        if (fluid == FogType.LAVA || fluid == FogType.POWDER_SNOW) return;

        var previousShader = RenderSystem.getShader();
        int previousTexture = RenderSystem.getShaderTexture(0);
        float previousFogStart = RenderSystem.getShaderFogStart();
        float previousFogEnd = RenderSystem.getShaderFogEnd();
        try {
            WonderlandSkyboxes.renderMoonfallSky(pose.last().pose(), partialTick);
        } finally {
            RenderSystem.setShader(() -> previousShader);
            RenderSystem.setShaderTexture(0, previousTexture);
            RenderSystem.setShaderFogStart(previousFogStart);
            RenderSystem.setShaderFogEnd(previousFogEnd);
        }
    }
}
