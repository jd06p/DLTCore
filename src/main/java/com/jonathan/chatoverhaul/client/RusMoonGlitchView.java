package com.jonathan.chatoverhaul.client;

import com.jonathan.chatoverhaul.ChatOverhaul;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.sound.SoundEvent.SoundSourceEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChatOverhaul.MODID, value = Dist.CLIENT)
public final class RusMoonGlitchView {
    private static final ResourceLocation MOONGLITCH = new ResourceLocation("thebrokenscript", "moonglitch");
    private static final Set<SoundInstance> PLAYING = Collections.newSetFromMap(new IdentityHashMap<>());
    private static ClientLevel soundLevel;

    private RusMoonGlitchView() {}

    public static boolean isActive() {
        return !PLAYING.isEmpty() && Minecraft.getInstance().level == soundLevel;
    }

    @SubscribeEvent
    public static void onSourceStarted(SoundSourceEvent event) {
        var sound = event.getSound();
        if (!MOONGLITCH.equals(sound.getLocation())) return;
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;
        if (level == null) return;
        minecraft.execute(() -> {
            if (minecraft.level != level || !minecraft.getSoundManager().isActive(sound)) return;
            if (soundLevel != level) PLAYING.clear();
            soundLevel = level;
            PLAYING.add(sound);
        });
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || soundLevel == null) return;
        var minecraft = Minecraft.getInstance();
        if (minecraft.level != soundLevel) {
            clear();
            return;
        }
        var sounds = minecraft.getSoundManager();
        PLAYING.removeIf(sound -> !sounds.isActive(sound));
        if (PLAYING.isEmpty()) clear();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }

    private static void clear() {
        PLAYING.clear();
        soundLevel = null;
    }
}
