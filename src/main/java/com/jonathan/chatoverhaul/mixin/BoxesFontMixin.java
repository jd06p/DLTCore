package com.jonathan.chatoverhaul.mixin;

import com.jonathan.chatoverhaul.client.BoxesOverlay;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.client.gui.Font$StringRenderOutput")
abstract class BoxesFontMixin {
    @Shadow float x;
    @Shadow float y;
    @Shadow @Final private boolean dropShadow;
    @Shadow @Final private float r;
    @Shadow @Final private float g;
    @Shadow @Final private float b;
    @Shadow @Final private float a;

    @Shadow
    private void addEffect(BakedGlyph.Effect effect) {
        throw new AssertionError();
    }

    // This call is reached only for rendered glyphs, with x still at that glyph's origin.
    @Inject(method = "accept", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Font;renderChar(Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;ZZFFFLorg/joml/Matrix4f;Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFI)V"))
    private void dltcore$corruptGlyph(int index, Style style, int codePoint, CallbackInfoReturnable<Boolean> cir) {
        if (dropShadow) {
            return;
        }
        int ticks = BoxesOverlay.textChaseTicks();
        if (ticks == 0 || RenderSystem.getVertexSorting() != VertexSorting.ORTHOGRAPHIC_Z) {
            return;
        }

        // Keep each fragment stable across frames, then reseed it several times a second.
        int seed = (ticks / 6) * 0x9E3779B9 ^ index * 0x85EBCA6B ^ codePoint * 0xC2B2AE35;
        seed ^= Float.floatToIntBits(x) * 31 + Float.floatToIntBits(y);
        seed ^= seed >>> 16;
        seed *= 0x7FEB352D;
        seed ^= seed >>> 15;
        if ((seed & 31) >= 5 + Math.min(5, ticks / 32)) {
            return;
        }

        float left = x + ((seed >>> 5) & 3) - 1;
        float top = y + ((seed >>> 7) & 7);
        float right = left + 2 + ((seed >>> 10) & 3);
        float bottom = top + 1 + ((seed >>> 12) & 3);
        var textColor = style.getColor();
        int rgb = textColor == null ? 0 : textColor.getValue();
        float shade = (seed & 0x4000) == 0 ? 0.95F : 0.22F;
        float red = textColor == null ? r : (rgb >> 16 & 255) / 255.0F;
        float green = textColor == null ? g : (rgb >> 8 & 255) / 255.0F;
        float blue = textColor == null ? b : (rgb & 255) / 255.0F;
        // Draw through Font's own decoration batch slightly in front of the glyph and background.
        addEffect(new BakedGlyph.Effect(left, bottom, right, top, 0.03F,
                red * shade, green * shade, blue * shade, a));
    }
}
