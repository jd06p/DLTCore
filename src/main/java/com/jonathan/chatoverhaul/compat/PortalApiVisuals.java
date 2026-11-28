package com.jonathan.chatoverhaul.compat;

import net.kyrptonaught.customportalapi.CustomPortalApiRegistry;
import net.kyrptonaught.customportalapi.CustomPortalBlock;
import net.kyrptonaught.customportalapi.util.PortalLink;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public final class PortalApiVisuals {
    private PortalApiVisuals() {}

    public static int color(Block frame) {
        PortalLink link = CustomPortalApiRegistry.getPortalLinkFromBase(frame);
        return link == null ? -1 : PortalVisuals.color(link.dimID);
    }

    public static int color(Level level, BlockPos pos) {
        if (level.getBlockState(pos).getBlock() instanceof CustomPortalBlock portal) {
            return color(portal.getPortalBase(level, pos));
        }
        return -1;
    }
}
