package com.jonathan.chatoverhaul.mixin;

import com.jonathan.chatoverhaul.client.WonderlandExitGuard;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Apply the menu state after The Broken Script's NoPauseMixin also writes the button at init TAIL.
@Mixin(value = PauseScreen.class, priority = 1100)
public abstract class WonderlandPauseScreenMixin {
    @Unique private Button dltcore$leave;

    @Inject(method = "init", at = @At("TAIL"))
    private void dltcore$initExit(CallbackInfo ci) {
        dltcore$leave = WonderlandExitGuard.leaveButton((PauseScreen) (Object) this);
        dltcore$refreshExit();
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void dltcore$refreshWonderlandLeaveButton(GuiGraphics graphics, int mouseX, int mouseY,
                                                      float partialTick, CallbackInfo ci) {
        dltcore$refreshExit();
    }

    @Unique
    private void dltcore$refreshExit() {
        if (dltcore$leave == null) return;
        dltcore$leave.active = !WonderlandExitGuard.restrictExit();
    }
}
