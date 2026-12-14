package com.jonathan.chatoverhaul.client;

import com.jonathan.chatoverhaul.ChatOverhaul;
import com.jonathan.chatoverhaul.worldgen.HubSkyfireFeature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.LinkedHashSet;
import java.util.Set;

@Mod.EventBusSubscriber(modid = ChatOverhaul.MODID, value = Dist.CLIENT)
public final class HubSkyfireParticles {
    private static final int RADIUS = 48;
    private static final int MAX_ANCHORS = 12;
    private static final RandomSource RANDOM = RandomSource.create();
    private static final Set<BlockPos> ANCHORS = new LinkedHashSet<>();
    private static ClientLevel activeLevel;

    private HubSkyfireParticles() {}

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level != activeLevel) {
            ANCHORS.clear();
            activeLevel = level;
        }
        if (level == null || mc.player == null || mc.isPaused() || !HubSkyfireFeature.allowsSkyfire(level)) {
            return;
        }
        Block flame = ForgeRegistries.BLOCKS.getValue(HubSkyfireFeature.FLAME);
        if (flame == null) {
            return;
        }

        BlockPos player = mc.player.blockPosition();
        ANCHORS.removeIf(pos -> Math.abs(pos.getX() - player.getX()) > RADIUS
                || Math.abs(pos.getZ() - player.getZ()) > RADIUS
                || !level.hasChunkAt(pos) || !level.getBlockState(pos).is(flame));

        // Sample loaded columns instead of scanning sections or forcing chunk loads.
        for (int i = 0; i < 96 && ANCHORS.size() < MAX_ANCHORS; i++) {
            int x = player.getX() + RANDOM.nextInt(2 * RADIUS + 1) - RADIUS;
            int z = player.getZ() + RANDOM.nextInt(2 * RADIUS + 1) - RADIUS;
            if (!level.hasChunk(x >> 4, z >> 4)) {
                continue;
            }
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
            BlockPos pos = new BlockPos(x, y, z);
            if (level.getBlockState(pos).is(flame)
                    && y - level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) >= 24) {
                ANCHORS.add(pos);
            }
        }

        ParticleStatus detail = mc.options.particles().get();
        if (detail == ParticleStatus.MINIMAL && (level.getGameTime() & 3) != 0) {
            return;
        }
        for (BlockPos anchor : ANCHORS) {
            emit(mc, level, anchor);
            if (detail == ParticleStatus.ALL && ANCHORS.size() <= 6) {
                emit(mc, level, anchor);
            }
        }
    }

    private static void emit(Minecraft mc, ClientLevel level, BlockPos anchor) {
        double x = anchor.getX() + 0.5 + (RANDOM.nextDouble() - 0.5) * 14;
        double z = anchor.getZ() + 0.5 + (RANDOM.nextDouble() - 0.5) * 14;
        int columnX = (int) Math.floor(x);
        int columnZ = (int) Math.floor(z);
        if (!level.hasChunk(columnX >> 4, columnZ >> 4)) {
            return;
        }
        double y = anchor.getY() + 2 - RANDOM.nextDouble() * 38;
        int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING, columnX, columnZ);
        if (y <= surface + 3) {
            return;
        }

        var type = RANDOM.nextInt(5) == 0 ? ParticleTypes.END_ROD : ParticleTypes.SOUL_FIRE_FLAME;
        var particle = mc.particleEngine.createParticle(type, x, y, z, 0, 0, 0);
        if (particle != null) {
            particle.setParticleSpeed((RANDOM.nextDouble() - 0.5) * 0.12,
                    -0.38 - RANDOM.nextDouble() * 0.48, (RANDOM.nextDouble() - 0.5) * 0.12);
            particle.setLifetime(19 + RANDOM.nextInt(18));
        }
    }
}
