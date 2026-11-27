package com.deadlyhunter.bloodarsenalreawakened.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record BloodMoonPacket(boolean active) {
    public static void encode(BloodMoonPacket packet, FriendlyByteBuf buf) {
        buf.writeBoolean(packet.active());
    }

    public static BloodMoonPacket decode(FriendlyByteBuf buf) {
        return new BloodMoonPacket(buf.readBoolean());
    }

    public static void handle(BloodMoonPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.setBloodMoon(packet.active())));
        context.get().setPacketHandled(true);
    }
}
