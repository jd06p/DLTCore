package com.jonathan.chatoverhaul.client;

import com.google.gson.JsonParser;
import com.jonathan.chatoverhaul.ChatOverhaul;
import com.jonathan.chatoverhaul.ritual.VoidCreature;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.io.IOException;
import java.io.UncheckedIOException;

@Mod.EventBusSubscriber(modid = ChatOverhaul.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class VoidCreatureRenderer extends EntityRenderer<VoidCreature> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("dltcore", "textures/entity/voidcreature.png");
    private static final ResourceLocation MODEL = new ResourceLocation("dltcore", "geo/voidcreature.geo.json");
    private final ModelPart model;

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(VoidCreature.TYPE.get(), VoidCreatureRenderer::new);
    }

    private VoidCreatureRenderer(EntityRendererProvider.Context context) {
        super(context);
        // Static, unrotated box UVs. Bake once per resource reload using the logical atlas dimensions.
        try (var reader = context.getResourceManager().openAsReader(MODEL)) {
            var geometry = JsonParser.parseReader(reader).getAsJsonObject()
                    .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            var description = geometry.getAsJsonObject("description");
            MeshDefinition mesh = new MeshDefinition();
            for (var element : geometry.getAsJsonArray("bones")) {
                var bone = element.getAsJsonObject();
                var boxes = CubeListBuilder.create();
                for (var part : bone.getAsJsonArray("cubes")) {
                    var cube = part.getAsJsonObject();
                    var origin = cube.getAsJsonArray("origin");
                    var size = cube.getAsJsonArray("size");
                    var uv = cube.getAsJsonArray("uv");
                    float width = size.get(0).getAsFloat(), height = size.get(1).getAsFloat();
                    // The pose already reverses X. Reflecting each box's position here
                    // without reflecting its UVs puts the painted seams on the outside.
                    boxes.texOffs(uv.get(0).getAsInt(), uv.get(1).getAsInt())
                            .addBox(origin.get(0).getAsFloat(), -origin.get(1).getAsFloat() - height,
                                    origin.get(2).getAsFloat(), width, height, size.get(2).getAsFloat());
                }
                mesh.getRoot().addOrReplaceChild(bone.get("name").getAsString(), boxes, PartPose.ZERO);
            }
            model = LayerDefinition.create(mesh, description.get("texture_width").getAsInt(),
                    description.get("texture_height").getAsInt()).bakeRoot();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load " + MODEL, e);
        }
    }

    @Override public ResourceLocation getTextureLocation(VoidCreature entity) { return TEXTURE; }

    @Override public void render(VoidCreature entity, float yaw, float partialTick, PoseStack pose,
                                 MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.scale(-1, -1, 1);
        model.render(pose, buffers.getBuffer(RenderType.entityTranslucent(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
