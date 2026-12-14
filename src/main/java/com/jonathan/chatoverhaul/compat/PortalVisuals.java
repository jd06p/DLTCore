package com.jonathan.chatoverhaul.compat;

import com.jonathan.chatoverhaul.network.ChatOverhaulNetwork;
import com.jonathan.chatoverhaul.network.PortalTravelPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PacketDistributor;

import java.util.Map;

public final class PortalVisuals {
    public static final ResourceLocation CPA_BLOCK = new ResourceLocation("cpapireforged", "custom_portal_block");
    public static final ResourceLocation NATIVE_MOONFALL_BLOCK = new ResourceLocation("the_arg_container", "moonfalldimension_portal");
    public static final int MOONFALL = 0xADD8E6;
    public static final int ALPHAVER = 0xF5D237;
    private static final Map<ResourceLocation, Integer> COLORS = Map.of(
            new ResourceLocation("the_arg_container", "soul_d"), 0x880808,
            new ResourceLocation("thebrokenscript", "day_b"), 0x621E8C,
            new ResourceLocation("the_arg_container", "hub"), ALPHAVER,
            new ResourceLocation("the_arg_container", "moonfalldimension"), MOONFALL);

    private PortalVisuals() {}

    public static int color(ResourceLocation dimension) {
        return dimension == null ? -1 : COLORS.getOrDefault(dimension, -1);
    }

    public static void confirmTravel(Level source, Entity entity, int color) {
        if (color >= 0 && entity instanceof ServerPlayer player && player.level() != source) {
            ChatOverhaulNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                    new PortalTravelPacket(color, player.level().dimension().location()));
        }
    }
}
