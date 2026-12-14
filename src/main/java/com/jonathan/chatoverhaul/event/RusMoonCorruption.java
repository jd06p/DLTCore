package com.jonathan.chatoverhaul.event;

import com.jonathan.chatoverhaul.ChatOverhaul;
import net.mcreator.interpritation.network.ThebrokenscriptModVariables.MapVariables;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChatOverhaul.MODID)
public final class RusMoonCorruption {
    private static final long START_TIME = 30L * 24_000L;

    private RusMoonCorruption() {}

    public interface StartState {
        boolean dltcore$moonCorruptionStarted();
        void dltcore$markMoonCorruptionStarted();
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !ModList.get().isLoaded("thebrokenscript")) return;
        var overworld = event.getServer().overworld();
        var data = MapVariables.get(overworld);
        if (!(data instanceof StartState state) || state.dltcore$moonCorruptionStarted()) return;

        if (overworld.getDayTime() >= START_TIME) {
            data.moonphase = 1;
            state.dltcore$markMoonCorruptionStarted();
            data.syncData(overworld);
        } else if (data.moonphase != 0) {
            // Establish the pre-event state when installing into an older save.
            data.moonphase = 0;
            data.syncData(overworld);
        }
    }
}
