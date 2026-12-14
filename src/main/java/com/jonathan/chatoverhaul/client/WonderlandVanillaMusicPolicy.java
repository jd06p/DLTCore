package com.jonathan.chatoverhaul.client;

import com.jonathan.chatoverhaul.registry.DLTCoreSounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.RegistryObject;

import java.util.Map;
import java.util.Set;

/** Controls MusicManager selections while leaving other sound playback alone. */
public final class WonderlandVanillaMusicPolicy {
    public static final Set<ResourceLocation> VANILLA_MUSIC_ALLOWED_DIMENSIONS = Set.of(
            new ResourceLocation("the_wonderland", "sarcophagus"),
            new ResourceLocation("the_wonderland", "no_mans_land"),
            new ResourceLocation("the_wonderland", "what_once_was"),
            new ResourceLocation("the_wonderland", "endless_field"),
            new ResourceLocation("the_wonderland", "compliance"),
            new ResourceLocation("the_wonderland", "dlrowmaerd"),
            new ResourceLocation("the_wonderland", "corners"),
            new ResourceLocation("the_wonderland", "maze"));

    record Track(RegistryObject<SoundEvent> sound, boolean exclusive) {}

    private static final Track THE_VOID = new Track(DLTCoreSounds.THE_VOID_MUSIC, false);
    private static final Map<ResourceLocation, Track> CUSTOM_MUSIC = Map.of(
            new ResourceLocation("the_arg_container", "soul_d"), THE_VOID,
            new ResourceLocation("the_wonderland", "dlrowmaerd"), THE_VOID,
            new ResourceLocation("the_wonderland", "maze"), THE_VOID,
            new ResourceLocation("the_wonderland", "no_mans_land"), THE_VOID,
            new ResourceLocation("the_wonderland", "endless_forest"), THE_VOID,
            new ResourceLocation("the_wonderland", "wonderland"), new Track(DLTCoreSounds.WONDERLAND_MUSIC, true),
            new ResourceLocation("the_wonderland", "false_wonderland"), new Track(DLTCoreSounds.FALSE_WONDERLAND_MUSIC, true),
            new ResourceLocation("the_wonderland", "accountability"), new Track(DLTCoreSounds.ACCOUNTABILITY_MUSIC, true));

    /** Dimensions where vanilla background music is silent, with no replacement track. */
    public static final Set<ResourceLocation> SILENT_MUSIC_DIMENSIONS = Set.of(
            new ResourceLocation("thebrokenscript", "clan_void"),
            new ResourceLocation("thebrokenscript", "day_a"),
            new ResourceLocation("thebrokenscript", "day_b"),
            new ResourceLocation("thebrokenscript", "null_torture"));

    private WonderlandVanillaMusicPolicy() {}

    static Track track(ResourceLocation dimension) {
        return dimension == null ? null : CUSTOM_MUSIC.get(dimension);
    }

    public static boolean shouldBlockVanillaBackgroundMusic(ResourceLocation dimension) {
        if (dimension == null) return false;
        if (CUSTOM_MUSIC.containsKey(dimension) || SILENT_MUSIC_DIMENSIONS.contains(dimension)) return true;

        // Preserve DLTCore's existing Wonderland music policy for all other dimensions.
        return "the_wonderland".equals(dimension.getNamespace())
                && !VANILLA_MUSIC_ALLOWED_DIMENSIONS.contains(dimension);
    }

    public static boolean shouldBlock(ResourceLocation dimension, ResourceLocation sound) {
        if (sound == null) return false;
        Track track = track(dimension);
        return (track != null && track.exclusive()) || (shouldBlockVanillaBackgroundMusic(dimension)
                && "minecraft".equals(sound.getNamespace()) && sound.getPath().startsWith("music."));
    }
}
