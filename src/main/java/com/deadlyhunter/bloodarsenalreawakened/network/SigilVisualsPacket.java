package com.deadlyhunter.bloodarsenalreawakened.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record SigilVisualsPacket(int entityId, boolean wings, boolean halo, float charge) {
    public static void encode(SigilVisualsPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.entityId());
        buf.writeBoolean(packet.wings());
        buf.writeBoolean(packet.halo());
        buf.writeFloat(packet.charge());
    }

    public static SigilVisualsPacket decode(FriendlyByteBuf buf) {
        return new SigilVisualsPacket(buf.readVarInt(), buf.readBoolean(), buf.readBoolean(), buf.readFloat());
    }

    public static void handle(SigilVisualsPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.setSigilVisuals(packet)));
        context.get().setPacketHandled(true);
    }
}
