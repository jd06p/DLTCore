package com.jonathan.chatoverhaul.registry;

import com.jonathan.chatoverhaul.ChatOverhaul;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Sound events owned by DLTCore. */
public final class DLTCoreSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ChatOverhaul.MODID);

    public static final RegistryObject<SoundEvent> THE_VOID_MUSIC = SOUND_EVENTS.register(
            "music.thevoid",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ChatOverhaul.MODID, "music.thevoid")));
    public static final RegistryObject<SoundEvent> WONDERLAND_MUSIC = registerSound("music.wonderland");
    public static final RegistryObject<SoundEvent> FALSE_WONDERLAND_MUSIC = registerSound("music.falsewonderland");
    public static final RegistryObject<SoundEvent> ACCOUNTABILITY_MUSIC = registerSound("music.accountability");

    public static final RegistryObject<SoundEvent> CRITICAL_ACTIVATE = SOUND_EVENTS.register(
            "critical.activate",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ChatOverhaul.MODID, "critical.activate")));

    public static final RegistryObject<SoundEvent> CRITICAL_DEACTIVATE = SOUND_EVENTS.register(
            "critical.deactivate",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ChatOverhaul.MODID, "critical.deactivate")));

    public static final RegistryObject<SoundEvent> AUTHOR_QUESTION = registerSound("author.question");
    public static final RegistryObject<SoundEvent> AUTHOR_EXPLANATION = registerSound("author.explanation");
    public static final RegistryObject<SoundEvent> AUTHOR_FAREWELL = registerSound("author.farewell");

    private DLTCoreSounds() {}

    private static RegistryObject<SoundEvent> registerSound(String path) {
        return SOUND_EVENTS.register(path,
                () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ChatOverhaul.MODID, path)));
    }

    public static void register(IEventBus modEventBus) {
        SOUND_EVENTS.register(modEventBus);
    }
}
