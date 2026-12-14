package com.jonathan.chatoverhaul.mixin;

import com.jonathan.chatoverhaul.worldgen.AlphaVegetation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StructureStart.class)
abstract class AlphaTreeStructureMixin {
    @Inject(method = "placeInChunk", at = @At("HEAD"), cancellable = true)
    private void dltcore$checkTreeRoot(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                                       RandomSource random, BoundingBox bounds, ChunkPos chunk, CallbackInfo ci) {
        if (!AlphaVegetation.isAlpha(level.getLevel())) return;
        StructureStart start = (StructureStart) (Object) this;
        var id = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(start.getStructure());
        if (id == null || !"time_versa".equals(id.getNamespace())) return;

        // Bottom log in each rigid alpha_tree template, relative to its rotation pivot.
        BlockPos offset = switch (id.getPath()) {
            case "tree_1" -> new BlockPos(3, 0, 3);
            case "tree_2" -> new BlockPos(6, 0, 6);
            case "tree_3" -> new BlockPos(4, 0, 9);
            default -> null;
        };
        if (offset == null || start.getPieces().isEmpty()
                || !(start.getPieces().get(0) instanceof PoolElementStructurePiece piece)) return;

        // Every intersecting chunk checks the same support, even after the trunk is placed.
        BlockPos root = piece.getPosition().offset(offset.rotate(piece.getRotation()));
        var soil = level.getBlockState(root.below());
        if (!level.getFluidState(root).isEmpty() || !soil.getFluidState().isEmpty()
                || !(AlphaVegetation.isAlphaGrass(soil) || soil.is(BlockTags.DIRT))) {
            ci.cancel();
        }
    }
}
