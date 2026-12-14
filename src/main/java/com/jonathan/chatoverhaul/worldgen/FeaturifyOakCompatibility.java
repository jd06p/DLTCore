package com.jonathan.chatoverhaul.worldgen;

import com.mojang.logging.LogUtils;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.RandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.fml.ModList;

public final class FeaturifyOakCompatibility {
    private static final String BEE_OAK_ID = "minecraft:oak_bees_0002";
    private static final ResourceLocation BEE_OAK = new ResourceLocation(BEE_OAK_ID);
    private static final ResourceLocation TALL_OAK = beta("fancy_oak");
    private static final ResourceKey<PlacedFeature> PLAIN_OAK =
        ResourceKey.create(Registries.PLACED_FEATURE, new ResourceLocation("minecraft", "oak_checked"));
    private static final Map<ResourceLocation, ResourceLocation> BIOME_SELECTORS = Map.of(
        beta("beta_forest"), beta("trees_beta_forest_bees"),
        beta("beta_rainforest"), beta("trees_beta_rainforest_bees"),
        beta("beta_seasonal_forest"), beta("trees_beta_seasonal_forest_bees"),
        beta("beta_shrubland"), beta("trees_beta_sparse_bees"),
        beta("beta_swampland"), beta("trees_beta_sparse_bees")
    );

    private FeaturifyOakCompatibility() {
    }

    public static Holder<PlacedFeature> resolveFallback(
        Holder<PlacedFeature> fallback, FeaturePlaceContext<RandomFeatureConfiguration> context
    ) {
        if (!fallback.is(BEE_OAK) || !ModList.get().isLoaded("featurify")
            || !isPresetSelector(context) || !FeaturifyAccess.isBeeOakDisabled()) {
            return fallback;
        }

        // Use the registered holder so Featurify still applies its own rules to oak_checked.
        return context.level().registryAccess().registryOrThrow(Registries.PLACED_FEATURE).getHolder(PLAIN_OAK)
            .<Holder<PlacedFeature>>map(holder -> holder).orElse(fallback);
    }

    public static boolean isTallOakDisabled(
        Holder<PlacedFeature> selected, FeaturePlaceContext<RandomFeatureConfiguration> context
    ) {
        return selected.is(TALL_OAK) && isPresetSelector(context);
    }

    private static boolean isPresetSelector(FeaturePlaceContext<RandomFeatureConfiguration> context) {
        var level = context.level();
        ResourceLocation selectorId = level.getBiome(context.origin()).unwrapKey()
            .map(ResourceKey::location).map(BIOME_SELECTORS::get).orElse(null);
        if (selectorId == null) {
            return false;
        }

        ConfiguredFeature<?, ?> selector =
            level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).get(selectorId);
        return selector != null && selector.config() == context.config();
    }

    private static ResourceLocation beta(String path) {
        return new ResourceLocation("moderner_beta", path);
    }

    // Featurify is optional. Resolve its live configuration without linking its classes at startup.
    private record FeaturifyAccess(Method getConfig, Field disableAll, Method getPlacedFeatures, Method isDisabled) {
        private static final FeaturifyAccess API = findApi();
        private static volatile boolean readFailed;

        private static FeaturifyAccess findApi() {
            try {
                Class<?> mod = Class.forName("com.faboslav.featurify.common.Featurify");
                Method getConfig = mod.getMethod("getConfig");
                Class<?> config = getConfig.getReturnType();
                Class<?> entry = Class.forName("com.faboslav.featurify.common.config.data.PlacedFeatureData");
                return new FeaturifyAccess(getConfig, config.getField("disableAllPlacedFeatures"),
                    config.getMethod("getPlacedFeatureData"), entry.getMethod("isDisabled"));
            } catch (ReflectiveOperationException | LinkageError exception) {
                LogUtils.getLogger().warn("Could not resolve Featurify's oak configuration API", exception);
                return null;
            }
        }

        private static boolean isBeeOakDisabled() {
            if (API == null || readFailed) {
                return false;
            }
            try {
                Object config = API.getConfig.invoke(null);
                if (config == null || API.disableAll.getBoolean(config)) {
                    return false;
                }
                Object entry = ((Map<?, ?>) API.getPlacedFeatures.invoke(config)).get(BEE_OAK_ID);
                return entry != null && Boolean.TRUE.equals(API.isDisabled.invoke(entry));
            } catch (ReflectiveOperationException exception) {
                readFailed = true;
                LogUtils.getLogger().warn("Could not read Featurify's oak configuration", exception);
                return false;
            }
        }
    }
}
