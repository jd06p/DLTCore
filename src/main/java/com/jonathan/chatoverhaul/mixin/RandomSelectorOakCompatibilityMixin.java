package com.jonathan.chatoverhaul.mixin;

import com.jonathan.chatoverhaul.worldgen.FeaturifyOakCompatibility;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.RandomSelectorFeature;
import net.minecraft.world.level.levelgen.feature.WeightedPlacedFeature;
import net.minecraft.world.level.levelgen.feature.configurations.RandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RandomSelectorFeature.class)
abstract class RandomSelectorOakCompatibilityMixin {
    @Redirect(
        method = "place",
        at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/feature/configurations/RandomFeatureConfiguration;defaultFeature:Lnet/minecraft/core/Holder;")
    )
    private Holder<PlacedFeature> dltcore$resolveOakFallback(
        RandomFeatureConfiguration configuration, FeaturePlaceContext<RandomFeatureConfiguration> context
    ) {
        return FeaturifyOakCompatibility.resolveFallback(configuration.defaultFeature, context);
    }

    @Redirect(
        method = "place",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/feature/WeightedPlacedFeature;place(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)Z")
    )
    private boolean dltcore$placeSelectedTree(
        WeightedPlacedFeature selected, WorldGenLevel level, ChunkGenerator generator,
        RandomSource random, BlockPos origin, FeaturePlaceContext<RandomFeatureConfiguration> context
    ) {
        // The selector returns this result directly. A suppressed tall oak consumes its own
        // attempt without falling through to the short-oak branch.
        return !FeaturifyOakCompatibility.isTallOakDisabled(selected.feature, context)
            && selected.place(level, generator, random, origin);
    }
}
