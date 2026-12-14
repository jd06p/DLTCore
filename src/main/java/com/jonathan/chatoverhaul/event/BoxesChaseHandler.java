package com.jonathan.chatoverhaul.event;

import com.jonathan.chatoverhaul.ChatOverhaul;
import com.jonathan.chatoverhaul.config.ChatOverhaulServerConfig;
import com.jonathan.chatoverhaul.ritual.VoidCreature;
import com.jonathan.chatoverhaul.network.BoxesChasePacket;
import com.jonathan.chatoverhaul.network.ChatOverhaulNetwork;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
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

@Mod.EventBusSubscriber(modid = ChatOverhaul.MODID)
public final class BoxesChaseHandler {
    private static final int PROXIMITY_ONLY = -1;

    // Scripted selectors use full AABB widths. Zero and proximity-only use AI follow range.
    private static final Map<ResourceLocation, Integer> CHASERS = Map.ofEntries(
            chase("dltcore:void_creature", PROXIMITY_ONLY),
            chase("thebrokenscript:circuit", 1500),
            chase("thebrokenscript:integrity_bossfight", 4000),
            chase("thebrokenscript:siluet_chase", 0),
            chase("thebrokenscript:the_broken_end", 1500),
            chase("the_wonderland:wondertree_chasing", 64),
            chase("the_wonderland:the_entity_chasing", 0),
            chase("the_wonderland:the_red_eye_chasing", 128),
            chase("the_wonderland:the_eye_chasing", 128),
            chase("the_wonderland:err_66", 512),
            chase("the_wonderland:yourmind_chase", 300),
            chase("the_wonderland:the_sphere_chase", 200),
            chase("the_wonderland:silhouette_chase", 0),
            chase("the_wonderland:skinless_chase", 200),
            chase("the_wonderland:demonic_cross_aggressive", 128),
            chase("the_wonderland:remembrance_cross_aggressive", 128),
            chase("the_arg_container:evil_user_0", 0),
            chase("the_arg_container:void_entity_geckolib", PROXIMITY_ONLY),
            chase("the_wonderland:the_spawn_chase", PROXIMITY_ONLY),
            chase("the_wonderland:sanguine", PROXIMITY_ONLY),
            chase("the_wonderland:lithic", PROXIMITY_ONLY),
            chase("the_wonderland:eyeless", PROXIMITY_ONLY),
            chase("the_wonderland:the_hoarder_chase", PROXIMITY_ONLY),
            chase("thebrokenscript:nothingiswatchingchase", PROXIMITY_ONLY),
            chase("the_wonderland:eyed_flesh_jumpscare", PROXIMITY_ONLY),
            chase("the_wonderland:no_one", PROXIMITY_ONLY),
            chase("end_watchers:end_watcher_jumpscare", PROXIMITY_ONLY),
            chase("thebrokenscript:sub_anomaly_1", PROXIMITY_ONLY),
            chase("the_wonderland:somebody", PROXIMITY_ONLY),
            chase("the_wonderland:someone", PROXIMITY_ONLY));

    private static final Map<Entity, Integer> LOADED = new HashMap<>();
    private static final Set<ServerPlayer> ACTIVE = new HashSet<>();

    private BoxesChaseHandler() {}

    private static Map.Entry<ResourceLocation, Integer> chase(String id, int selectorWidth) {
        return Map.entry(new ResourceLocation(id), selectorWidth);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onJoin(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        if (!event.getLevel().isClientSide() && (entity instanceof Mob || entity instanceof VoidCreature)) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
            Integer width = id == null ? null : CHASERS.get(id);
            if (width != null) {
                LOADED.put(entity, width);
            }
        }
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide()) LOADED.remove(event.getEntity());
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || LOADED.isEmpty() && ACTIVE.isEmpty()) {
            return;
        }
        Set<ServerPlayer> targets = new HashSet<>();
        LOADED.entrySet().removeIf(entry -> entry.getKey().isRemoved());
        LOADED.forEach((entity, selectorWidth) -> {
            if (!entity.isAlive()) return;
            if (selectorWidth == PROXIMITY_ONLY) {
                for (var nearby : entity.level().players()) {
                    if (nearby instanceof ServerPlayer player && canSeeEffect(entity, player, selectorWidth)) {
                        targets.add(player);
                    }
                }
            } else if (entity instanceof Mob mob && mob.getTarget() instanceof ServerPlayer player
                    && canSeeEffect(mob, player, selectorWidth)) {
                targets.add(player);
            }
        });
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            boolean active = targets.contains(player);
            if (active != ACTIVE.contains(player)) {
                if (active) {
                    ACTIVE.add(player);
                } else {
                    ACTIVE.remove(player);
                }
                send(player, active);
            }
        }
    }

    private static boolean canSeeEffect(Entity entity, ServerPlayer player, int selectorWidth) {
        return !(player instanceof FakePlayer) && player.isAlive() && !player.isSpectator()
                && !player.hasDisconnected() && player.level() == entity.level()
                && inChaseRange(entity, player, selectorWidth);
    }

    private static boolean inChaseRange(Entity entity, ServerPlayer player, int selectorWidth) {
        if (entity instanceof VoidCreature) {
            int radius = ChatOverhaulServerConfig.RITUAL_RADIUS.get();
            return entity.distanceToSqr(player) <= radius * radius;
        }
        if (!(entity instanceof Mob mob)) return false;
        if (selectorWidth > 0) {
            return AABB.ofSize(mob.position(), selectorWidth, selectorWidth, selectorWidth)
                    .intersects(player.getBoundingBox());
        }
        double range = mob.getAttributeValue(Attributes.FOLLOW_RANGE);
        return mob.distanceToSqr(player) <= range * range;
    }

    private static void send(ServerPlayer player, boolean active) {
        if (!player.hasDisconnected()) {
            ChatOverhaulNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                    new BoxesChasePacket(player.level().dimension().location(), active));
        }
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && ACTIVE.remove(player)) {
            send(player, false);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        ACTIVE.remove(event.getOriginal());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ACTIVE.remove(event.getEntity());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        LOADED.clear();
        ACTIVE.clear();
    }
}
