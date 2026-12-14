package com.jonathan.chatoverhaul.mixin.lunar;

import com.mojang.blaze3d.systems.RenderSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.mrbysco.lunar.client.MoonHandler", remap = false)
abstract class LunarMoonTintMixin {
    @Redirect(method = "colorTheMoon", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderColor(FFFF)V"))
    private static void dltcore$neutralizeLunarMoonTint(float red, float green, float blue, float alpha) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
