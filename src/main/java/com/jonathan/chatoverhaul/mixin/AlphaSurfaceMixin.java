package com.jonathan.chatoverhaul.mixin;

import com.jonathan.chatoverhaul.worldgen.AlphaSoil;
import net.minecraft.core.Registry;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BlockColumn;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.SurfaceSystem;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SurfaceSystem.class)
abstract class AlphaSurfaceMixin {
    // ModernFix's prefetched column writes directly to sections, bypassing ProtoChunk.
    @Redirect(method = "buildSurface", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/chunk/BlockColumn;setBlock(ILnet/minecraft/world/level/block/state/BlockState;)V"))
    private void dltcore$setSurface(BlockColumn column, int y, BlockState state, RandomState random,
                                    BiomeManager manager, Registry<Biome> biomes, boolean legacy,
                                    WorldGenerationContext context, ChunkAccess chunk, NoiseChunk noise,
                                    SurfaceRules.RuleSource rules) {
        column.setBlock(y, AlphaSoil.replace(chunk, state));
    }
}
