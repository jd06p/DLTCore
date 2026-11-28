package com.jonathan.chatoverhaul.client;

import com.jonathan.chatoverhaul.ChatOverhaul;
import com.jonathan.chatoverhaul.compat.PortalVisuals;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = ChatOverhaul.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class MoonfallPortalModels {
    private static final ResourceLocation EAST_WEST = new ResourceLocation(ChatOverhaul.MODID, "block/moonfall_portal_ew");
    private static final ResourceLocation NORTH_SOUTH = new ResourceLocation(ChatOverhaul.MODID, "block/moonfall_portal_ns");

    private MoonfallPortalModels() {}

    @SubscribeEvent
    public static void registerModels(ModelEvent.RegisterAdditional event) {
        if (ForgeRegistries.BLOCKS.containsKey(PortalVisuals.NATIVE_MOONFALL_BLOCK)) {
            event.register(EAST_WEST);
            event.register(NORTH_SOUTH);
        }
    }

    @SubscribeEvent
    public static void replaceModels(ModelEvent.ModifyBakingResult event) {
        replace(event, "axis=z", EAST_WEST);
        replace(event, "axis=x", NORTH_SOUTH);
    }

    private static void replace(ModelEvent.ModifyBakingResult event, String variant, ResourceLocation modelId) {
        BakedModel replacement = event.getModels().get(modelId);
        if (replacement != null) {
            event.getModels().replace(new ModelResourceLocation(PortalVisuals.NATIVE_MOONFALL_BLOCK, variant), replacement);
        }
    }

    @SubscribeEvent
    public static void registerTint(RegisterColorHandlersEvent.Block event) {
        Block block = ForgeRegistries.BLOCKS.getValue(PortalVisuals.NATIVE_MOONFALL_BLOCK);
        if (block != null && block != Blocks.AIR) {
            event.register((state, view, pos, tint) -> tint == 4 ? 0xFF000000 | PortalVisuals.MOONFALL : -1, block);
        }
    }
}
