package com.jonathan.chatoverhaul.client;

import com.jonathan.chatoverhaul.ChatOverhaul;
import com.jonathan.chatoverhaul.mixin.RenderChunkRegionLevelAccessor;
import com.jonathan.chatoverhaul.mixin.cpapi.EmbeddiumWorldSliceAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = ChatOverhaul.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class WonderlandVegetationColors {
    public static final ResourceLocation GRASS_MODEL = new ResourceLocation(ChatOverhaul.MODID, "block/wonderflesh_grass_tinted");
    private static final ResourceKey<Block> WONDERFLESH_GRASS = ResourceKey.create(
            Registries.BLOCK, new ResourceLocation("the_wonderland", "wonderflesh_grass_block"));
    private static final ResourceKey<Level> WONDERLAND = ResourceKey.create(
            Registries.DIMENSION, new ResourceLocation("the_wonderland", "wonderland"));
    private static final ResourceKey<Level> FALSE_WONDERLAND = ResourceKey.create(
            Registries.DIMENSION, new ResourceLocation("the_wonderland", "false_wonderland"));
    private static final ResourceKey<Level> ACCOUNTABILITY = ResourceKey.create(
            Registries.DIMENSION, new ResourceLocation("the_wonderland", "accountability"));

    private WonderlandVegetationColors() {}

    public static int color(BlockAndTintGetter view) {
        Level level = view instanceof Level direct ? direct
                : view instanceof RenderChunkRegionLevelAccessor region ? region.dltcore$getTintLevel()
                : view instanceof EmbeddiumWorldSliceAccessor slice ? slice.dltcore$getWorld() : null;
        if (level == null) return -1;
        var dimension = level.dimension();
        if (WONDERLAND.equals(dimension)) return 0xDDDDDD;
        if (FALSE_WONDERLAND.equals(dimension) || ACCOUNTABILITY.equals(dimension)) return 0xFF0000;
        return -1;
    }

    public static boolean isWonderfleshGrass(BlockState state) {
        return state.getBlockHolder().is(WONDERFLESH_GRASS);
    }

    public static int fixedLeafColor(BlockState state, BlockAndTintGetter view, int tintIndex) {
        return tintIndex == 0 && (state.is(Blocks.BIRCH_LEAVES) || state.is(Blocks.SPRUCE_LEAVES))
                ? color(view) : -1;
    }

    public static BakedModel grassModel(BakedModel original, BlockState state, BlockAndTintGetter view) {
        if (isWonderfleshGrass(state) && color(view) != -1) {
            var models = Minecraft.getInstance().getModelManager();
            BakedModel tinted = models.getModel(GRASS_MODEL);
            if (tinted != models.getMissingModel()) return tinted;
        }
        return original;
    }

    @SubscribeEvent
    public static void registerGrassColor(RegisterColorHandlersEvent.Block event) {
        Block grass = ForgeRegistries.BLOCKS.getValue(WONDERFLESH_GRASS.location());
        if (grass != null && grass.builtInRegistryHolder().is(WONDERFLESH_GRASS)) {
            event.register((state, view, pos, tintIndex) -> tintIndex == 0 ? color(view) : -1, grass);
        }
    }

    @SubscribeEvent
    public static void registerGrassModel(ModelEvent.RegisterAdditional event) {
        if (ModList.get().isLoaded("the_wonderland")) event.register(GRASS_MODEL);
    }
}
