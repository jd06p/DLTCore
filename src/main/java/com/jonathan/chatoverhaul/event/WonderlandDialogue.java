package com.jonathan.chatoverhaul.event;

import java.util.Comparator;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public final class WonderlandDialogue {
    public static final double RADIUS = 32.0;
    private static final ThreadLocal<Origin> CURRENT = new ThreadLocal<>();

    private WonderlandDialogue() {}

    private record Origin(Entity speaker, ServerLevel level, Vec3 position) {}

    // The injected boundary restores the returned token on both normal and exceptional exit.
    public static Object open(Entity entity, LevelAccessor world, double x, double y, double z,
                              String procedure) {
        Origin previous = CURRENT.get();
        if (isWonderland(entity) && entity.level() instanceof ServerLevel level) {
            CURRENT.set(new Origin(entity, level, entity.position()));
        } else if (previous == null && entity instanceof Player && entity.level() instanceof ServerLevel level) {
            Vec3 position = entity.position();
            Entity speaker = findSpeaker(level, position, procedure);
            CURRENT.set(new Origin(speaker, level, position));
        } else if (previous == null && world instanceof ServerLevelAccessor serverLevel) {
            CURRENT.set(new Origin(null, serverLevel.getLevel(), new Vec3(x, y, z)));
        }
        return previous;
    }

    public static void close(Object previous) {
        if (previous == null) CURRENT.remove();
        else CURRENT.set((Origin) previous);
    }

    public static Runnable capture(Runnable action) {
        Origin source = CURRENT.get();
        if (source == null) return action;
        return () -> {
            Origin previous = CURRENT.get();
            CURRENT.set(source);
            try {
                action.run();
            } finally {
                close(previous);
            }
        };
    }

    public static void spawned(Entity entity) {
        Origin current = CURRENT.get();
        if (current != null && current.speaker() == null && isWonderland(entity)
                && entity.level() instanceof ServerLevel level) {
            CURRENT.set(new Origin(entity, level, entity.position()));
        }
    }

    public static void deliver(PlayerList players, Component message, boolean overlay) {
        Origin source = CURRENT.get();
        if (source == null) return;
        ServerLevel level = source.level();
        Vec3 position = source.position();
        Entity speaker = source.speaker();
        if (speaker != null) {
            if (speaker.isRemoved()) {
                for (ServerLevel candidate : level.getServer().getAllLevels()) {
                    Entity moved = candidate.getEntity(speaker.getUUID());
                    if (isWonderland(moved) && !moved.isRemoved()) {
                        speaker = moved;
                        break;
                    }
                }
            }
            if (speaker.level() instanceof ServerLevel current) {
                level = current;
                position = speaker.position();
            }
        }
        if (level.getServer().getPlayerList() != players) return;
        Component dialogue = formatDialogue(message);
        for (var player : level.players()) {
            if (player.distanceToSqr(position) <= RADIUS * RADIUS) player.sendSystemMessage(dialogue, overlay);
        }
    }

    // Original literal mappings, including the encoded newline in "coming.".
    // Only Wonderland procedure output reaches here. Countdown, HOME, already
    // encoded lines and other messages keep the original component unchanged.
    private static Component formatDialogue(Component message) {
        String encoded = switch (message.getString()) {
            case "friends are waiting for us." -> "ZnJpZW5kcyBhcmUgd2FpdGluZyBmb3IgdXMu";
            case "come here." -> "Y29tZSBoZXJlLg==";
            case "look at me." -> "bG9vayBhdCBtZS4=";
            case "i know who you are." -> "aSBrbm93IHdobyB5b3UgYXJlLg==";
            case "hello." -> "aGVsbG8u";
            case "don't be afraid" -> "ZG9uJ3QgYmUgYWZyYWlk";
            case "don't run" -> "ZG9uJ3QgcnVu";
            case "there is nothing to be afraid of" -> "dGhlcmUgaXMgbm90aGluZyB0byBiZSBhZnJhaWQgb2Y=";
            case "can you see me?" -> "Y2FuIHlvdSBzZWUgbWU/";
            case "coming." -> "Y29taW5nLgo=";
            case "i see you" -> "aSBzZWUgeW91";
            case "follow me" -> "Zm9sbG93IG1l";
            case "where are you, friend?" -> "d2hlcmUgYXJlIHlvdSwgZnJpZW5kPw==";
            case "it is time to go, my friend." -> "aXQgaXMgdGltZSB0byBnbywgbXkgZnJpZW5kLg==";
            case "over here, my friend." -> "b3ZlciBoZXJlLCBteSBmcmllbmQu";
            case "you can trust me, do not worry." -> "eW91IGNhbiB0cnVzdCBtZSwgZG8gbm90IHdvcnJ5Lg==";
            case "keep playing." -> "a2VlcCBwbGF5aW5nLg==";
            case "let's play a game" -> "bGV0J3MgcGxheSBhIGdhbWU=";
            case "you have 10 seconds to run away or hide" -> "eW91IGhhdmUgMTAgc2Vjb25kcyB0byBydW4gYXdheSBvciBoaWRl";
            case "ready or not, here i come!" -> "cmVhZHkgb3Igbm90LCBoZXJlIGkgY29tZSE=";
            case "hello" -> "aGVsbG8=";
            case "i want you to follow me." -> "aSB3YW50IHlvdSB0byBmb2xsb3cgbWUu";
            case "somewhere" -> "c29tZXdoZXJl";
            case "friend" -> "ZnJpZW5k";
            case "yes. of course." -> "eWVzLiBvZiBjb3Vyc2Uu";
            case "i just want to help." -> "aSBqdXN0IHdhbnQgdG8gaGVscC4=";
            case "it is okay, come here." -> "aXQgaXMgb2theSwgY29tZSBoZXJlLg==";
            case "do not treat a friend like that." -> "ZG8gbm90IHRyZWF0IGEgZnJpZW5kIGxpa2UgdGhhdC4=";
            case "our friend. don't listen to him." -> "b3VyIGZyaWVuZC4gZG9uJ3QgbGlzdGVuIHRvIGhpbS4=";
            case "our good friend." -> "b3VyIGdvb2QgZnJpZW5kLg==";
            case "our friend." -> "b3VyIGZyaWVuZC4=";
            case "it's me." -> "aXQncyBtZS4=";
            default -> null;
        };
        return encoded == null ? message : Component.literal(encoded).withStyle(message.getStyle());
    }

    // Chat reactions are player-event callbacks. Resolve the corresponding speaker
    // family before the original procedure queues any part of the conversation.
    private static Entity findSpeaker(ServerLevel level, Vec3 position, String procedure) {
        String prefix = switch (procedure) {
            case "DemonChatProcedure", "EtherealDemonIsNearTickProcedure" -> "ethereal_demon";
            case "NoOneChatProcedure" -> "no_one";
            case "SkinlessChatProcedure" -> "skinless";
            case "SorrowChatProcedure" -> "sorrow";
            case "YourmindIsNearTickProcedure" -> "yourmind";
            default -> null;
        };
        if (prefix == null) return null;
        return level.getEntitiesOfClass(Entity.class, AABB.ofSize(position, 2 * RADIUS, 2 * RADIUS, 2 * RADIUS),
                        entity -> isWonderland(entity) && !entity.isRemoved()
                                && ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()).getPath().startsWith(prefix)
                                && entity.distanceToSqr(position) <= RADIUS * RADIUS)
                .stream().min(Comparator.comparingDouble(entity -> entity.distanceToSqr(position))).orElse(null);
    }

    private static boolean isWonderland(Entity entity) {
        if (entity == null) return false;
        var type = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        return type != null && "the_wonderland".equals(type.getNamespace());
    }
}
