package com.jonathan.chatoverhaul.mixin.cpapi;

import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.world.WorldSlice", remap = false)
public interface EmbeddiumWorldSliceAccessor {
    @Accessor("world")
    ClientLevel dltcore$getWorld();
}
