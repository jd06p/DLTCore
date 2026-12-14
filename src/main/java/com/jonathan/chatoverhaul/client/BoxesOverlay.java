package com.jonathan.chatoverhaul.client;

import com.jonathan.chatoverhaul.ChatOverhaul;
import com.jonathan.chatoverhaul.network.BoxesChasePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class BoxesOverlay {
    private static LocalPlayer chasedPlayer;
    private static int chaseTicks;

    private BoxesOverlay() {}

    public static void apply(BoxesChasePacket packet) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.level().dimension().location().equals(packet.dimension())) {
            return;
        }
        if (!packet.active()) {
            clear();
        } else if (player.isAlive() && chasedPlayer != player) {
            clear();
            chasedPlayer = player;
        }
    }

    public interface WorldCreation {
        int dltcore$hardcoreCorruptionTicks();
    }

    /** Zero keeps font rendering on its normal path. */
    public static int textChaseTicks() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null && mc.screen instanceof WorldCreation creation) {
            return creation.dltcore$hardcoreCorruptionTicks();
        }
        if (chasedPlayer == null) {
            return 0;
        }
        return mc.player == chasedPlayer && chasedPlayer.isAlive() ? chaseTicks : 0;
    }

    private static void clear() {
        chasedPlayer = null;
        chaseTicks = 0;
    }

    @Mod.EventBusSubscriber(modid = ChatOverhaul.MODID, value = Dist.CLIENT)
    public static final class Lifecycle {
        private Lifecycle() {}

        @SubscribeEvent
        public static void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.END && chasedPlayer != null) {
                if (Minecraft.getInstance().player != chasedPlayer || !chasedPlayer.isAlive()) {
                    clear();
                } else {
                    chaseTicks++;
                }
            }
        }

        @SubscribeEvent
        public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            clear();
        }
    }
}
