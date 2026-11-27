package com.deadlyhunter.bloodarsenalreawakened.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record DiscoveryPacket(List<String> keys, boolean fresh) {
    public static void encode(DiscoveryPacket packet, FriendlyByteBuf buf) {
        buf.writeBoolean(packet.fresh());
        buf.writeVarInt(packet.keys().size());
        for (String key : packet.keys()) buf.writeUtf(key);
    }

    public static DiscoveryPacket decode(FriendlyByteBuf buf) {
        boolean fresh = buf.readBoolean();
        int size = buf.readVarInt();
        List<String> keys = new ArrayList<>(size);
        for (int i = 0; i < size; i++) keys.add(buf.readUtf());
        return new DiscoveryPacket(keys, fresh);
    }

    public static void handle(DiscoveryPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.addDiscoveries(packet)));
        context.get().setPacketHandled(true);
    }
}
