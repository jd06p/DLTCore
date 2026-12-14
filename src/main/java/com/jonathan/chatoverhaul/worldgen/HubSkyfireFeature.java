package com.jonathan.chatoverhaul.worldgen;

import com.jonathan.chatoverhaul.ChatOverhaul;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class HubSkyfireFeature extends Feature<NoneFeatureConfiguration> {
    public static final ResourceLocation HUB = new ResourceLocation("the_arg_container", "hub");
    public static final ResourceLocation FLAME = new ResourceLocation("the_arg_container", "celestial_flame");
    private static final ResourceLocation ORIGINAL = new ResourceLocation("the_arg_container", "skyfire_feature");
    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, ChatOverhaul.MODID);
    // The original one-block template has this vertical offset in its configured feature.
    public static final int ALTITUDE = 47;

    static {
        FEATURES.register("hub_skyfire", HubSkyfireFeature::new);
        FEATURES.register("alpha_tree", () -> new AlphaVegetation("tree"));
        FEATURES.register("alpha_salt", () -> new AlphaVegetation("salt"));
        FEATURES.register("alpha_firetree", () -> new AlphaVegetation("firetree_feature"));
        FEATURES.register("alpha_flamelily", () -> new AlphaVegetation("flamelily_feature"));
        FEATURES.register("alpha_hydrangea", () -> new AlphaVegetation("hydrangea"));
    }

    private HubSkyfireFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    public static void register(IEventBus bus) {
        FEATURES.register(bus);
    }

    public static boolean allowsSkyfire(Level level) {
        return HUB.equals(level.dimension().location()) || AlphaVegetation.isAlpha(level);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        if (!allowsSkyfire(level.getLevel())) {
            return false;
        }

        BlockPos origin = context.origin();
        BlockPos flamePos = origin.above(ALTITUDE);
        var flame = ForgeRegistries.BLOCKS.getValue(FLAME);
        // A previous placement in the same column becomes the top of WORLD_SURFACE_WG.
        if (flame == null || level.isOutsideBuildHeight(flamePos) || level.getBlockState(origin.below()).is(flame)
                || !level.getBlockState(flamePos).isAir()) {
            return false;
        }

        var original = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).get(ORIGINAL);
        return original != null && original.place(level, context.chunkGenerator(), context.random(), origin);
    }
}
