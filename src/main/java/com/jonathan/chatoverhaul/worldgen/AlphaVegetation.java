package com.jonathan.chatoverhaul.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraftforge.registries.ForgeRegistries;

public final class AlphaVegetation extends Feature<NoneFeatureConfiguration> {
    private static final ResourceLocation ALPHA = new ResourceLocation("time_versa", "alpha");
    private static final ResourceLocation GRASS = new ResourceLocation("time_versa", "grassblock");
    private final ResourceLocation original;

    AlphaVegetation(String path) {
        super(NoneFeatureConfiguration.CODEC);
        original = new ResourceLocation("the_arg_container", path);
    }

    public static boolean isAlpha(Level level) {
        return ALPHA.equals(level.dimension().location());
    }

    public static boolean isAlphaGrass(BlockState state) {
        return GRASS.equals(ForgeRegistries.BLOCKS.getKey(state.getBlock()));
    }

    // Alpha uses one biome for land and ocean. Check the final column after patch spread.
    private static boolean isOpenWater(WorldGenLevel level, BlockPos target) {
        if (target.getY() != level.getSeaLevel()
                || level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, target.getX(), target.getZ()) != target.getY()) {
            return false;
        }
        BlockPos water = target.below();
        var support = level.getBlockState(water);
        if (!support.is(Blocks.WATER) || !support.getFluidState().isSource()) return false;
        // Reject small pools and the immediate shoreline without loading distant chunks.
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (!level.getBlockState(water.relative(direction, 4)).is(Blocks.WATER)) return false;
        }
        return true;
    }

    private boolean placeLily(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        if (!level.getBlockState(context.origin().below()).is(Blocks.WATER)) return false;
        var configured = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).get(original);
        if (configured == null || !(configured.config() instanceof RandomPatchConfiguration patch)) return false;

        var random = context.random();
        int spread = patch.xzSpread() + 1;
        int vertical = patch.ySpread() + 1;
        boolean placed = false;
        for (int i = 0; i < patch.tries(); i++) {
            BlockPos target = context.origin().offset(random.nextInt(spread) - random.nextInt(spread),
                    random.nextInt(vertical) - random.nextInt(vertical),
                    random.nextInt(spread) - random.nextInt(spread));
            if (!level.isEmptyBlock(target) || !isOpenWater(level, target)) continue;
            placed |= patch.feature().value().place(level, context.chunkGenerator(), random, target);
        }
        return placed;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var pos = context.origin();
        if (!isAlpha(level.getLevel()) || level.isOutsideBuildHeight(pos) || !level.isEmptyBlock(pos)) return false;
        if ("flamelily_feature".equals(original.getPath())) return placeLily(context);
        var soil = level.getBlockState(pos.below());
        if ("salt".equals(original.getPath())) {
            // ARG replaces the surface with falling sand. Avoid canopies and unsupported ledges.
            if (!isAlphaGrass(soil) && !soil.is(BlockTags.DIRT) && !soil.is(BlockTags.SAND)) return false;
            BlockPos support = pos.below(2);
            if (!level.getBlockState(support).isFaceSturdy(level, support, Direction.UP)) return false;
        } else if (!isAlphaGrass(soil) && !soil.is(Blocks.GRASS_BLOCK)) {
            return false;
        }
        var feature = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).get(original);
        return feature != null && feature.place(level, context.chunkGenerator(), context.random(), pos);
    }
}
