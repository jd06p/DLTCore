package com.jonathan.chatoverhaul.ritual;

import com.jonathan.chatoverhaul.ChatOverhaul;
import com.jonathan.chatoverhaul.config.ChatOverhaulServerConfig;
import com.jonathan.chatoverhaul.network.ChatOverhaulNetwork;
import com.jonathan.chatoverhaul.network.RitualPacket;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ChatOverhaul.MODID)
public final class VoidRitual {
    private static final ResourceLocation NOISE = new ResourceLocation("the_arg_container", "noise_gem_tile");
    private static final long MANIFEST_MS = 34_000, FINISH_MS = 44_000;
    private record Site(ServerLevel level, BlockPos center) {}
    private static final Map<Site, VoidRitual> ACTIVE = new HashMap<>();
    private final Site site;
    private final BlockEntity sign;
    private final UUID id = UUID.randomUUID();
    private final Set<UUID> listeners = new HashSet<>();
    // Zero on dedicated servers. The local client reports only time when both
    // its audio engine and the integrated world were paused, never ordinary lag.
    private static volatile long pausedMillis;
    private final long started = Util.getMillis() - pausedMillis;
    private final int radius = ChatOverhaulServerConfig.RITUAL_RADIUS.get();
    private VoidCreature creature;

    private VoidRitual(Site site, BlockEntity sign) {
        this.site = site;
        this.sign = sign;
    }

    public static void accountForLocalPause(long millis) {
        pausedMillis += millis;
    }

    // ritual.nbt: crop the empty export padding to x/z 1..3, y 0..2.
    // The center air cell (2,1,2) becomes the sign. All rotations are identical.
    private static boolean matches(ServerLevel level, BlockPos center) {
        var tile = ForgeRegistries.BLOCKS.getValue(NOISE);
        if (tile == null || tile == Blocks.AIR) return false;
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos mid = center.offset(x, 0, z);
                if (!level.hasChunkAt(mid) || !level.getBlockState(mid.below()).is(tile)) return false;
                boolean corner = x != 0 && z != 0;
                if (!mid.equals(center) && !(corner ? level.getBlockState(mid).is(tile) : level.isEmptyBlock(mid)))
                    return false;
                if (!(corner || mid.equals(center) ? level.getBlockState(mid.above()).is(tile)
                        : level.isEmptyBlock(mid.above()))) return false;
            }
        }
        return level.getBlockState(center).is(Blocks.OAK_SIGN);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void place(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player instanceof FakePlayer
                || !event.getPlacedBlock().is(Blocks.OAK_SIGN)) return;
        ServerLevel level = player.serverLevel();
        BlockPos center = event.getPos().immutable();
        if (!matches(level, center)) return;
        Site site = new Site(level, center);
        BlockEntity sign = level.getBlockEntity(center);
        VoidRitual previous = ACTIVE.get(site);
        if (sign == null || previous != null && previous.sign == sign) return;
        if (previous != null) previous.cleanup();
        VoidRitual ritual = new VoidRitual(site, sign);
        ACTIVE.put(site, ritual);
        for (ServerPlayer nearby : level.players()) {
            if (ritual.inRange(nearby)) {
                ritual.listeners.add(nearby.getUUID());
                ritual.send(nearby, true);
            }
        }
    }

    private boolean inRange(ServerPlayer player) {
        return player.serverLevel() == site.level && !player.hasDisconnected() && !(player instanceof FakePlayer)
                && site.center.distToCenterSqr(player.position()) <= radius * radius;
    }

    private void send(ServerPlayer player, boolean start) {
        ChatOverhaulNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new RitualPacket(id, start));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ACTIVE.isEmpty()) return;
        long now = Util.getMillis() - pausedMillis;
        Set<ServerPlayer> disconnect = new HashSet<>();
        ACTIVE.values().removeIf(ritual -> {
            if (ritual.advance(now, disconnect)) return false;
            ritual.cleanup();
            return true;
        });
        // Tear down first: disconnecting the integrated host may immediately close the level.
        for (ServerPlayer player : disconnect) {
            if (!player.hasDisconnected()) player.connection.disconnect(Component.literal("Here I am."));
        }
    }

    private boolean advance(long now, Set<ServerPlayer> disconnect) {
        ServerLevel level = site.level;
        BlockPos pos = site.center;
        if (sign.isRemoved() || !level.hasChunkAt(pos) || level.getBlockEntity(pos) != sign
                || !level.getBlockState(pos).is(Blocks.OAK_SIGN)
                || creature != null && creature.isRemoved()) return false;
        long elapsed = now - started;
        if (elapsed >= FINISH_MS) {
            for (ServerPlayer player : level.players()) if (inRange(player)) disconnect.add(player);
            return false;
        }
        if (elapsed >= MANIFEST_MS && creature == null) {
            creature = VoidCreature.TYPE.get().create(level);
            if (creature == null) return false;
            // The support occupies the block above the sign. Model feet are at local Y zero.
            creature.moveTo(pos.getX() + 0.5, pos.getY() + 2, pos.getZ() + 0.5, 0, 0);
            if (!level.addFreshEntity(creature)) return false;
        }
        return true;
    }

    private void cleanup() {
        if (creature != null && !creature.isRemoved()) creature.discard();
        for (ServerPlayer player : site.level.players()) {
            if (listeners.contains(player.getUUID()) && !player.hasDisconnected()) send(player, false);
        }
        listeners.clear();
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            for (VoidRitual ritual : ACTIVE.values()) {
                if (ritual.listeners.remove(player.getUUID())) ritual.send(player, false);
            }
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            for (VoidRitual ritual : ACTIVE.values()) ritual.listeners.remove(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        ACTIVE.values().removeIf(ritual -> {
            if (ritual.site.level != level) return false;
            ritual.cleanup();
            return true;
        });
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) { ACTIVE.clear(); }
}
