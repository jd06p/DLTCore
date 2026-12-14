package com.jonathan.chatoverhaul.compat;

import net.kyrptonaught.customportalapi.CustomPortalApiRegistry;
import net.kyrptonaught.customportalapi.CustomPortalBlock;
import net.kyrptonaught.customportalapi.util.PortalLink;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

public final class PortalApiVisuals {
    private static final ResourceLocation ALPHAVER_FRAME = new ResourceLocation("the_arg_container", "hub_sky");

    private PortalApiVisuals() {}

    public static int color(Block frame) {
        PortalLink link = CustomPortalApiRegistry.getPortalLinkFromBase(frame);
        if (link == null) return -1;
        // The Alphaver frame keeps its visual identity across destination and igniter changes.
        if (ALPHAVER_FRAME.equals(ForgeRegistries.BLOCKS.getKey(frame))) return PortalVisuals.ALPHAVER;
        return PortalVisuals.color(link.dimID);
    }

    public static int color(Level level, BlockPos pos) {
        if (level.getBlockState(pos).getBlock() instanceof CustomPortalBlock portal) {
            return color(portal.getPortalBase(level, pos));
        }
        return -1;
    }
}
