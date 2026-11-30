package com.jonathan.chatoverhaul.mixin.wonderland;

import net.mcreator.thewonderland.block.LoaderDiamondBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = {
        "net.mcreator.thewonderland.block.LoaderDiamondBlock",
        "net.mcreator.thewonderland.block.LoaderRedstoneBlock"
}, remap = false)
public abstract class LoaderInteractionMixin {
    @Inject(method = "m_6227_(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;",
            at = @At("RETURN"), allow = 1)
    private void dltcore$sendLoaderMessage(BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit,
                                          CallbackInfoReturnable<InteractionResult> callback) {
        if (player instanceof ServerPlayer serverPlayer) {
            String message = state.getBlock() instanceof LoaderDiamondBlock ? "MFhEMXdBY2JNRGs=" : "cGtZS2t5TmZmcGc";
            serverPlayer.sendSystemMessage(Component.literal(message));
        }
    }
}
