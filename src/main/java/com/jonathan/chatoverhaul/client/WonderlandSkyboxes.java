package com.jonathan.chatoverhaul.client;

import com.jonathan.chatoverhaul.ChatOverhaul;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = ChatOverhaul.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class WonderlandSkyboxes {
    private static final ResourceKey<Level> WONDERLAND =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation("the_wonderland", "wonderland"));
    private static final ResourceKey<Level> ANSWER =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation("the_wonderland", "answer_dimension"));
    private static final ResourceKey<Level> MOONFALL =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation("the_arg_container", "moonfalldimension"));
    private static final ResourceLocation DAY = new ResourceLocation("customskyboxes", "day_sky/daywonderland.png");
    private static final ResourceLocation NIGHT = new ResourceLocation("customskyboxes", "night_sky/nightwonderland.png");
    private static final ResourceLocation ANSWER_TEXTURE = new ResourceLocation("customskyboxes", "sky/answersky.png");
    private static final ResourceLocation MOONFALL_TEXTURE = new ResourceLocation("customskyboxes", "sky/moonfallsky.png");
    private static final ResourceLocation CORRUPTED_MOON = new ResourceLocation("customskyboxes", "moon/corruptedmoon.png");
    private static final Set<ResourceLocation> CORRUPTED_MOON_DIMENSIONS = Set.of(
            ANSWER.location(), WONDERLAND.location(),
            new ResourceLocation("the_arg_container", "soul_d"),
            new ResourceLocation("the_wonderland", "depths"),
            new ResourceLocation("the_wonderland", "false_wonderland"),
            new ResourceLocation("the_wonderland", "no_mans_land"));
    private static final String SKY_PACKAGE = "org.cotii.customskyboxes.client.sky.";

    private static Object dayEntry;
    private static Object nightEntry;
    private static Object answerEntry;
    private static Object moonfallEntry;
    private static Object moonEntry;
    private static MethodHandle renderDome;
    private static MethodHandle renderCelestialLayers;
    private static final Rotation dayRotation = new Rotation();
    private static final Rotation nightRotation = new Rotation();
    private static boolean entryApiFailed;
    private static boolean rotationApiFailed;

    private WonderlandSkyboxes() {}

    @SubscribeEvent
    public static void registerReloadListener(RegisterClientReloadListenersEvent event) {
        if (ModList.get().isLoaded("customskyboxes")) {
            event.registerReloadListener((ResourceManagerReloadListener) WonderlandSkyboxes::reload);
        }
    }

    private static void reload(ResourceManager resources) {
        dayEntry = null;
        nightEntry = null;
        answerEntry = null;
        moonfallEntry = null;
        moonEntry = null;
        if (entryApiFailed) return;
        boolean hasDay = resources.getResource(DAY).isPresent();
        boolean hasNight = resources.getResource(NIGHT).isPresent();
        boolean hasAnswer = resources.getResource(ANSWER_TEXTURE).isPresent();
        boolean hasMoonfall = resources.getResource(MOONFALL_TEXTURE).isPresent();
        var moon = resources.getResource(CORRUPTED_MOON);
        if (!hasDay && !hasNight && !hasAnswer && !hasMoonfall && moon.isEmpty()) return;

        try {
            Class<?> params = Class.forName(SKY_PACKAGE + "SkyParams");
            Class<?> param = Class.forName(SKY_PACKAGE + "SkyParam");
            Object defaults = params.getField("EMPTY").get(null);
            Object smoothEdges = param.getField("SMOOTH_EDGES").get(null);
            // Custom Skyboxes stores boolean parameters as floats.
            Object domeParams = params.getMethod("with", param, Object.class)
                    .invoke(defaults, smoothEdges, 0.0f);
            Method ofTexture = Class.forName(SKY_PACKAGE + "SkyboxEntry")
                    .getMethod("ofTexture", ResourceLocation.class, boolean.class, params);
            if (hasDay) dayEntry = ofTexture.invoke(null, DAY, false, domeParams);
            if (hasNight) nightEntry = ofTexture.invoke(null, NIGHT, false, domeParams);
            if (hasAnswer) {
                try {
                    answerEntry = ofTexture.invoke(null, ANSWER_TEXTURE, false, domeParams);
                } catch (ReflectiveOperationException | LinkageError exception) {
                    LogUtils.getLogger().warn("Could not create the Answer skybox entry", exception);
                }
            }
            if (hasMoonfall) {
                try {
                    renderDome = MethodHandles.publicLookup().unreflect(
                            Class.forName(SKY_PACKAGE + "SkyDomeRenderer")
                                    .getMethod("renderIfOverride", Matrix4f.class, float.class));
                    moonfallEntry = ofTexture.invoke(null, MOONFALL_TEXTURE, false, domeParams);
                } catch (ReflectiveOperationException | LinkageError exception) {
                    LogUtils.getLogger().warn("Could not create the Moonfall skybox entry", exception);
                }
            }
            if (moon.isPresent()) {
                try (var stream = moon.get().open(); var image = NativeImage.read(stream)) {
                    if (image.getWidth() < 4 || image.getWidth() % 4 != 0
                            || image.getWidth() != 2 * image.getHeight()) {
                        LogUtils.getLogger().warn("Expected a 4 by 2 phase atlas in {}", CORRUPTED_MOON);
                    } else {
                        renderCelestialLayers = MethodHandles.publicLookup().unreflect(
                                Class.forName(SKY_PACKAGE + "SkyDomeRenderer")
                                        .getMethod("renderCelestialLayers", Matrix4f.class, float.class, int.class));
                        moonEntry = ofTexture.invoke(null, CORRUPTED_MOON, false, defaults);
                    }
                } catch (IOException | ReflectiveOperationException | LinkageError exception) {
                    LogUtils.getLogger().warn("Could not load the corrupted moon {}", CORRUPTED_MOON, exception);
                }
            }
        } catch (ReflectiveOperationException | LinkageError exception) {
            dayEntry = null;
            nightEntry = null;
            entryApiFailed = true;
            LogUtils.getLogger().warn("Could not create Wonderland skybox entries", exception);
        }
    }

    public static boolean inWonderland() {
        var level = Minecraft.getInstance().level;
        return level != null && WONDERLAND.equals(level.dimension());
    }

    public static boolean inStaticSkyDimension() {
        var level = Minecraft.getInstance().level;
        return level != null && (ANSWER.equals(level.dimension()) || MOONFALL.equals(level.dimension()));
    }

    public static boolean hasMoonfallSky() {
        var level = Minecraft.getInstance().level;
        return moonfallEntry != null && level != null && MOONFALL.equals(level.dimension());
    }

    public static boolean outsideOverworld() {
        var level = Minecraft.getInstance().level;
        return level != null && !Level.OVERWORLD.equals(level.dimension());
    }

    public static boolean hasEntries() {
        return dayEntry != null || nightEntry != null;
    }

    public static Object dimensionEntry(Object type) {
        if (isMoon(type) && hasCorruptedMoon()) return moonEntry;
        if (inWonderland()) return entry(type);
        if (!isSky(type)) return null;
        var level = Minecraft.getInstance().level;
        if (level == null) return null;
        if (ANSWER.equals(level.dimension())) return answerEntry;
        return MOONFALL.equals(level.dimension()) ? moonfallEntry : null;
    }

    public static void renderMoonfallSky(Matrix4f skyMatrix, float partialTick) {
        try {
            renderDome.invokeExact(skyMatrix, partialTick);
        } catch (Throwable exception) {
            if (exception instanceof Error error) throw error;
            moonfallEntry = null;
            LogUtils.getLogger().warn("Could not render the Moonfall skybox", exception);
        }
    }

    public static boolean isMoon(Object type) {
        return type instanceof Enum<?> skyboxType && "MOON".equals(skyboxType.name());
    }

    public static boolean hasCorruptedMoon() {
        var level = Minecraft.getInstance().level;
        return moonEntry != null && level != null && CORRUPTED_MOON_DIMENSIONS.contains(level.dimension().location());
    }

    public static ResourceLocation moonTexture(ResourceLocation original) {
        return hasCorruptedMoon() ? CORRUPTED_MOON : original;
    }

    public static void renderCorruptedMoon(Matrix4f skyMatrix, float orbit, int phase) {
        try {
            renderCelestialLayers.invokeExact(skyMatrix, orbit, phase);
        } catch (Throwable exception) {
            if (exception instanceof Error error) throw error;
            moonEntry = null;
            LogUtils.getLogger().warn("Could not render the corrupted moon", exception);
        }
    }

    public static boolean isSky(Object type) {
        return type instanceof Enum<?> skyboxType && "SKY".equals(skyboxType.name());
    }

    public static Object entry(Object type) {
        return switch (((Enum<?>) type).name()) {
            case "DAY_SKY" -> dayEntry;
            case "NIGHT_SKY" -> nightEntry;
            default -> null;
        };
    }

    public static List<?> prepareRotation(Object type, long tick) {
        if (entry(type) == null || !ChatOverhaulConfig.CUSTOM_SKYBOXES_AUTO_ROTATION.get() || rotationApiFailed) {
            return List.of();
        }
        boolean day = "DAY_SKY".equals(((Enum<?>) type).name());
        int ticks = day ? ChatOverhaulConfig.CUSTOM_SKYBOXES_DAY_ROTATION_TICKS.get()
                : ChatOverhaulConfig.CUSTOM_SKYBOXES_NIGHT_ROTATION_TICKS.get();
        Rotation rotation = day ? dayRotation : nightRotation;
        if (rotation.ticks != ticks) {
            try {
                rotation.effects = List.of(RotationFactory.create(tick, ticks));
                rotation.ticks = ticks;
            } catch (ReflectiveOperationException | LinkageError exception) {
                rotationApiFailed = true;
                LogUtils.getLogger().warn("Could not create Wonderland rotation effects", exception);
                return List.of();
            }
        }
        return rotation.effects;
    }

    public static List<?> rotationSamples(Object type) {
        return switch (((Enum<?>) type).name()) {
            case "DAY_SKY" -> dayRotation.effects;
            case "NIGHT_SKY" -> nightRotation.effects;
            default -> List.of();
        };
    }

    private static final class Rotation {
        int ticks;
        List<?> effects = List.of();
    }

    private record RotationFactory(Constructor<?> constructor, Object rotation) {
        private static RotationFactory factory;

        static Object create(long tick, int ticks) throws ReflectiveOperationException {
            if (factory == null) {
                Class<?> effect = Class.forName(SKY_PACKAGE + "SkyEffects$Effect");
                Class<?> preset = Class.forName(SKY_PACKAGE + "CelestialPreset");
                Constructor<?> constructor = Class.forName(SKY_PACKAGE + "SkyEffects$Running")
                        .getDeclaredConstructor(effect, preset, long.class, int.class, int.class,
                                float.class, float.class, boolean.class, String.class);
                constructor.setAccessible(true);
                factory = new RotationFactory(constructor, effect.getField("ROTATION").get(null));
            }
            return factory.constructor.newInstance(factory.rotation, null, tick, ticks, 0xFFFFFF, 1f, 1f, true, null);
        }
    }
}
