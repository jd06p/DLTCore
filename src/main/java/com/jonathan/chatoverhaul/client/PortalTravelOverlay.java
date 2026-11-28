package com.jonathan.chatoverhaul.client;

import com.jonathan.chatoverhaul.ChatOverhaul;
import com.jonathan.chatoverhaul.compat.PortalApiVisuals;
import com.jonathan.chatoverhaul.compat.PortalVisuals;
import com.jonathan.chatoverhaul.network.PortalTravelPacket;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = ChatOverhaul.MODID, value = Dist.CLIENT)
public final class PortalTravelOverlay {
    private static final float RISE = 0.035F;
    private static final float FADE = 0.05F;
    private static ClientLevel level;
    private static int color = -1;
    private static float intensity;
    private static float previous;
    private static boolean vanillaContact;
    private static boolean arrivedInsidePortal;
    private static PortalTravelPacket arrival;
    private static int arrivalTicks;

    private PortalTravelOverlay() {}

    public static void arrived(PortalTravelPacket packet) {
        arrival = packet;
        arrivalTicks = 40;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || !player.isAlive()) {
            clearVisuals();
            level = null;
            return;
        }
        if (mc.level != level) {
            clearVisuals();
            level = mc.level;
        }

        previous = intensity;
        if (arrival != null && arrivalTicks-- <= 0) {
            arrival = null;
        }
        if (arrival != null && level.dimension().location().equals(arrival.destination())) {
            color = arrival.color();
            previous = intensity = Math.max(intensity, 0.85F);
            arrivedInsidePortal = true;
            arrival = null;
        }

        int contact = contactColor(player);
        if (vanillaContact) {
            clearVisuals();
            return;
        }
        if (contact < 0) {
            arrivedInsidePortal = false;
        }
        if (contact >= 0 && !arrivedInsidePortal) {
            color = contact;
            intensity = Math.min(1.0F, intensity + RISE);
        } else {
            intensity = Math.max(0.0F, intensity - FADE);
        }
    }

    private static int contactColor(LocalPlayer player) {
        Block cpaBlock = ForgeRegistries.BLOCKS.getValue(PortalVisuals.CPA_BLOCK);
        Block moonfall = ForgeRegistries.BLOCKS.getValue(PortalVisuals.NATIVE_MOONFALL_BLOCK);
        AABB box = player.getBoundingBox().deflate(0.001);
        vanillaContact = false;
        int result = -1;
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ),
                BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
            Block block = level.getBlockState(pos).getBlock();
            if (block == Blocks.NETHER_PORTAL || block == Blocks.END_PORTAL || block == Blocks.END_GATEWAY) {
                vanillaContact = true;
                return -1;
            }
            if (block == moonfall && block != Blocks.AIR) {
                result = PortalVisuals.MOONFALL;
            } else if (block == cpaBlock && block != Blocks.AIR && result < 0) {
                result = PortalApiVisuals.color(level, pos);
            }
        }
        return result;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPortalOverlay(RenderGuiOverlayEvent.Pre event) {
        if (!event.getOverlay().id().equals(VanillaGuiOverlay.PORTAL.id()) || color < 0 || vanillaContact) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != level || mc.player == null || mc.options.hideGui) {
            return;
        }
        float amount = Mth.lerp(event.getPartialTick(), previous, intensity);
        if (amount <= 0.0F) {
            return;
        }
        Block textureBlock = ForgeRegistries.BLOCKS.getValue(PortalVisuals.CPA_BLOCK);
        if (textureBlock == null || textureBlock == Blocks.AIR) {
            textureBlock = ForgeRegistries.BLOCKS.getValue(PortalVisuals.NATIVE_MOONFALL_BLOCK);
        }
        if (textureBlock == null || textureBlock == Blocks.AIR) {
            return;
        }
        event.setCanceled(true);
        GuiGraphics graphics = event.getGuiGraphics();
        var sprite = mc.getBlockRenderer().getBlockModelShaper().getParticleIcon(textureBlock.defaultBlockState());
        float squared = amount * amount;
        float alpha = (0.2F + 0.8F * squared * squared) * Math.min(1.0F, amount * 8.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        try {
            graphics.setColor((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F,
                    (color & 255) / 255.0F, alpha);
            graphics.blit(0, 0, -90, event.getWindow().getGuiScaledWidth(), event.getWindow().getGuiScaledHeight(), sprite);
        } finally {
            graphics.setColor(1, 1, 1, 1);
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        clearVisuals();
        arrival = null;
        level = null;
    }

    private static void clearVisuals() {
        color = -1;
        intensity = previous = 0;
        arrivedInsidePortal = false;
    }
}
