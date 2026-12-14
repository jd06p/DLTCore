package com.jonathan.chatoverhaul.client;

import com.jonathan.chatoverhaul.ChatOverhaul;
import com.jonathan.chatoverhaul.network.RitualPacket;
import com.jonathan.chatoverhaul.ritual.VoidCreature;
import net.minecraft.client.Minecraft;
import net.minecraft.Util;
import com.jonathan.chatoverhaul.ritual.VoidRitual;
import net.minecraftforge.event.TickEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.UUID;
import java.util.HashSet;
import java.util.Set;

@Mod.EventBusSubscriber(modid = ChatOverhaul.MODID, value = Dist.CLIENT)
public final class RitualAudio {
    private static UUID owner;
    private static final Set<UUID> sessions = new HashSet<>();
    private static long lastPausedTick;
    private static SoundInstance track;

    private RitualAudio() {}

    public static boolean active() { return !sessions.isEmpty(); }

    @SubscribeEvent
    public static void pause(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() != null && mc.isPaused()) {
            long now = Util.getMillis();
            if (lastPausedTick != 0) VoidRitual.accountForLocalPause(now - lastPausedTick);
            lastPausedTick = now;
        } else {
            lastPausedTick = 0;
        }
    }

    public static void apply(RitualPacket packet) {
        if (!packet.start()) {
            sessions.remove(packet.id());
            if (packet.id().equals(owner)) clear();
            return;
        }
        // In overlapping circles the newest start owns the single audio channel.
        if (!sessions.add(packet.id())) return;
        var sounds = Minecraft.getInstance().getSoundManager();
        sounds.stop();
        owner = packet.id();
        track = SimpleSoundInstance.forMusic(VoidCreature.MUSIC.get());
        sounds.play(track);
    }

    @SubscribeEvent
    public static void filter(PlaySoundEvent event) {
        SoundInstance sound = event.getSound();
        if (active() && sound != null && sound != track && sound.getSource() == SoundSource.MUSIC) {
            event.setSound(null);
        }
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        sessions.clear();
        lastPausedTick = 0;
        clear();
    }

    private static void clear() {
        if (track != null) Minecraft.getInstance().getSoundManager().stop(track);
        track = null;
        owner = null;
    }
}
