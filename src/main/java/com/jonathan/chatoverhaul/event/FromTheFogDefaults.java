package com.jonathan.chatoverhaul.event;

import com.jonathan.chatoverhaul.ChatOverhaul;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.timers.FunctionCallback;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChatOverhaul.MODID)
public final class FromTheFogDefaults {
    private static final ResourceLocation RARE = new ResourceLocation("watching", "config/sighting_chance/3_rare");
    private static final ResourceLocation DEFAULT = new ResourceLocation(ChatOverhaul.MODID,
            "fromthefog/default_herobrine_rarity");

    private FromTheFogDefaults() {}

    // Forge fires this while choosing a new world's initial spawn, even if another
    // mod supplies the location. Ordinary world opens and /reload skip this step.
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onCreateSpawn(LevelEvent.CreateSpawnPosition event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        var server = level.getServer();
        if (server.getFunctions().get(RARE).isEmpty()) return;
        var board = server.getScoreboard();
        var options = board.getObjective("ftf.configOptions");
        if (options != null && board.hasPlayerScore("sightingChanceConfig", options)) return;
        if (board.getObjective("sightingChanceConfig") != null) return; // legacy migration

        // The overworld runs scheduled functions after the server's #minecraft:load
        // functions. A one-shot timer also survives a save before the first tick.
        var data = event.getSettings();
        data.getScheduledEvents().schedule(DEFAULT.toString(), data.getGameTime() + 1,
                new FunctionCallback(DEFAULT));
    }
}
