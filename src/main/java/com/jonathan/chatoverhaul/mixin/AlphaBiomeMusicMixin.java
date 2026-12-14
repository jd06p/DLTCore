package com.jonathan.chatoverhaul.mixin;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.Music;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Minecraft.class)
abstract class AlphaBiomeMusicMixin {
    @Shadow public ClientLevel level;
    @Unique private static final ResourceLocation dltcore$alpha = new ResourceLocation("time_versa", "alpha");
    @Unique private static final ResourceLocation dltcore$hubBiome =
            new ResourceLocation("the_arg_container", "testalphaminecraftnet");

    // Keep vanilla's higher-priority music choices and let MusicManager own the timer and playback.
    @Redirect(method = "getSituationalMusic", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/biome/Biome;getBackgroundMusic()Ljava/util/Optional;"))
    private Optional<Music> dltcore$alphaMusic(Biome biome) {
        if (level != null && dltcore$alpha.equals(level.dimension().location())) {
            Biome hub = level.registryAccess().registryOrThrow(Registries.BIOME).get(dltcore$hubBiome);
            if (hub != null && hub.getBackgroundMusic().isPresent()) return hub.getBackgroundMusic();
        }
        return biome.getBackgroundMusic();
    }
}
