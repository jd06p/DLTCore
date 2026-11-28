package com.jonathan.chatoverhaul.network;

import com.jonathan.chatoverhaul.client.BoxesOverlay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record BoxesChasePacket(ResourceLocation dimension, boolean active) {
    public BoxesChasePacket(FriendlyByteBuf buf) {
        this(buf.readResourceLocation(), buf.readBoolean());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeResourceLocation(dimension);
        buf.writeBoolean(active);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> BoxesOverlay.apply(this)));
        context.setPacketHandled(true);
    }
}
