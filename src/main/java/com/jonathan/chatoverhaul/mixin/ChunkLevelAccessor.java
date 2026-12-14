package com.jonathan.chatoverhaul.mixin;

import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChunkAccess.class)
public interface ChunkLevelAccessor {
    @Accessor("levelHeightAccessor")
    LevelHeightAccessor dltcore$backingLevel();
}
