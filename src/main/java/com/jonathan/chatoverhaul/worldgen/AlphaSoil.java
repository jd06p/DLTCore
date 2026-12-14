package com.jonathan.chatoverhaul.worldgen;

import com.google.common.base.Suppliers;
import com.jonathan.chatoverhaul.mixin.ChunkLevelAccessor;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraftforge.registries.ForgeRegistries;

public final class AlphaSoil {
    private static final Supplier<Block> DIRT = Suppliers.memoize(() ->
            ForgeRegistries.BLOCKS.getValue(new ResourceLocation("the_arg_container", "dirt")));

    private AlphaSoil() {}

    public static BlockState replace(ChunkAccess chunk, BlockState state) {
        if (!state.is(Blocks.DIRT)) return state;
        var height = ((ChunkLevelAccessor) chunk).dltcore$backingLevel();
        if (height instanceof ServerLevel level && AlphaVegetation.isAlpha(level)) {
            Block dirt = DIRT.get();
            if (dirt != null && dirt != Blocks.AIR) return dirt.defaultBlockState();
        }
        return state;
    }
}
