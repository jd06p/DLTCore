package com.jonathan.chatoverhaul.network;

import com.jonathan.chatoverhaul.client.RitualAudio;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.UUID;
import java.util.function.Supplier;

public record RitualPacket(UUID id, boolean start) {
    public RitualPacket(FriendlyByteBuf buf) { this(buf.readUUID(), buf.readBoolean()); }
    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(id);
        buf.writeBoolean(start);
    }
    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> RitualAudio.apply(this)));
        context.setPacketHandled(true);
    }
}
