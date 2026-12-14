package com.jonathan.chatoverhaul.mixin.lunar;

import com.jonathan.chatoverhaul.event.LunarStartSound;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.mrbysco.lunar.commands.LunarCommands", remap = false)
abstract class LunarCommandsMixin {
    // The immediate command commits directly; its scheduling branch only sets a pending event.
    @Inject(method = "forceEvent", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lcom/mrbysco/lunar/LunarPhaseData;setActiveEvent(Lcom/mrbysco/lunar/api/ILunarEvent;)V"))
    private static void dltcore$playImmediateLunarStart(CommandContext<CommandSourceStack> command, boolean immediate,
                                                      CallbackInfoReturnable<Integer> cir) {
        LunarStartSound.play(command.getSource().getServer().overworld());
    }
}
