package com.jonathan.chatoverhaul.mixin.arg;

import net.mcreator.minecraftalphaargmod.network.TheArgContainerModVariables.MapVariables;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.mcreator.minecraftalphaargmod.TheArgContainerMod;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.mcreator.minecraftalphaargmod.procedures.ModCheckProcedure", remap = false)
public class AuthorDialogueMixin {
    // Multiple logins can pass the original check before its 200-tick callback
    // commits the shared flag. Only the first callback should queue the encounter.
    @Inject(method = "lambda$execute$7", at = @At("HEAD"), cancellable = true, require = 1)
    private static void chatoverhaul$checkAgain(LevelAccessor world, Entity player, CallbackInfo ci) {
        if (MapVariables.get(world).ModCheck) ci.cancel();
    }

    // Only the three spoken callbacks. Preserve the original Runnable and ARG queue.
    @Redirect(method = {"lambda$execute$5", "lambda$execute$4", "lambda$execute$3"},
            at = @At(value = "INVOKE", target = "Lnet/mcreator/minecraftalphaargmod/TheArgContainerMod;queueServerWork(ILjava/lang/Runnable;)V"),
            require = 3)
    private static void chatoverhaul$paceVoice(int originalTicks, Runnable next, Entity player) {
        // ARG 0.4.3 delays identify the lines. Round 22,050 Hz clips up to ticks, then pause.
        int ticks = switch (originalTicks) {
            case 100 -> 73 + 12;  // question
            case 60 -> 137 + 13;  // explanation
            case 40 -> 32 + 10;   // farewell
            default -> originalTicks;
        };
        chatoverhaul$queueLine(player.getServer(), next, ticks, System.nanoTime() + ticks * 50_000_000L);
    }

    @Unique
    private static void chatoverhaul$queueLine(MinecraftServer server, Runnable next, int ticks, long deadline) {
        TheArgContainerMod.queueServerWork(ticks, () -> {
            if (server == null || server != ServerLifecycleHooks.getCurrentServer()) return;
            // Catch-up ticks after a stall can run faster than the audio device.
            long remaining = deadline - System.nanoTime();
            if (remaining > 0) {
                chatoverhaul$queueLine(server, next, (int) ((remaining + 49_999_999L) / 50_000_000L), deadline);
            } else {
                next.run();
            }
        });
    }
}
