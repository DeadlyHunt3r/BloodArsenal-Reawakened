package com.deadlyhunter.bloodarsenalreawakened.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record EclipsePacket(boolean active) {
    public static void encode(EclipsePacket packet, FriendlyByteBuf buf) {
        buf.writeBoolean(packet.active());
    }

    public static EclipsePacket decode(FriendlyByteBuf buf) {
        return new EclipsePacket(buf.readBoolean());
    }

    public static void handle(EclipsePacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.setEclipse(packet.active())));
        context.get().setPacketHandled(true);
    }
}
