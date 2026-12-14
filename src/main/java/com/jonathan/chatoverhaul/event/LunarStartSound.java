package com.jonathan.chatoverhaul.event;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

public final class LunarStartSound {
    private static final ResourceLocation SIREN = new ResourceLocation("the_wonderland", "siren_scream_remake");

    private LunarStartSound() {}

    public static void play(Level level) {
        if (!(level instanceof ServerLevel serverLevel) || !Level.OVERWORLD.equals(serverLevel.dimension())) return;

        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(SIREN);
        if (sound == null) return;
        // Lunar sends its event update to all connected clients.
        for (ServerPlayer player : serverLevel.getServer().getPlayerList().getPlayers()) {
            player.playNotifySound(sound, SoundSource.HOSTILE, 1.0F, 1.0F);
        }
    }
}
