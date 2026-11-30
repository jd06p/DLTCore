package com.jonathan.chatoverhaul.mixin.wonderland;

import net.minecraft.network.chat.Component;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = {
        "net.mcreator.thewonderland.procedures.LoaderDiamondRightClickProcedure",
        "net.mcreator.thewonderland.procedures.LoaderRedstoneRightClickProcedure"
}, remap = false)
public abstract class LoaderBroadcastMixin {
    @Redirect(method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/players/PlayerList;m_240416_(Lnet/minecraft/network/chat/Component;Z)V"),
            allow = 1)
    private static void dltcore$suppressLoaderBroadcast(PlayerList players, Component message, boolean overlay) {
        // LoaderInteractionMixin sends the replacement using the clicking player from Block.use.
    }
}
