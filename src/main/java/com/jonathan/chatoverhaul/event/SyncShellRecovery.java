package com.jonathan.chatoverhaul.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.sumik.sync.api.networking.ShellUpdatePacket;
import net.sumik.sync.api.shell.Shell;
import net.sumik.sync.api.shell.ShellState;
import net.sumik.sync.api.shell.ShellStateContainer;

public final class SyncShellRecovery {
    private SyncShellRecovery() {}

    public static void validate(ServerPlayer player) {
        if (!(player instanceof Shell shell) || !shell.isArtificial()) return;

        // Loading a container can itself update Sync's cache. Iterate a snapshot.
        var ready = shell.getAvailableShellStates().filter(shell::canBeApplied)
                .filter(state -> state.getProgress() >= 1.0F).toList();
        for (ShellState state : ready) {
            if (!usable(player, shell, state) && shell.getShellStateByUuid(state.getUuid()) == state) {
                shell.remove(state);
            }
        }
        // Synchronize before the death/health packets trigger client-side shell selection.
        // With no target Sync lets vanilla handle drops and restoreFrom(..., false)
        // creates a natural player. Never replay a stored inventory or synthesize a body.
        // An empty list also matters if the last removal hasn't reached the client yet.
        new ShellUpdatePacket(player.level().dimension().location(), true,
                shell.getAvailableShellStates().toList()).send(player);
    }

    private static boolean usable(ServerPlayer player, Shell shell, ShellState state) {
        BlockPos pos = state.getPos();
        if (state.getWorld() == null || pos == null) return false;
        ServerLevel level = player.serverLevel().getServer().getLevel(
                ResourceKey.create(Registries.DIMENSION, state.getWorld()));
        if (level == null || !level.isInWorldBounds(pos)) return false;
        // Match Sync's transfer lookup even if the shell is in an unloaded chunk.
        level.getChunkAt(pos);
        ShellStateContainer container = ShellStateContainer.find(level, pos);
        ShellState live = container == null ? null : container.getShellState();
        return shell.canBeApplied(live) && state.getUuid().equals(live.getUuid())
                && live.getProgress() >= 1.0F && Float.isFinite(live.getHealth()) && live.getHealth() > 0;
    }
}
