package com.deadlyhunter.bloodarsenalreawakened.network;

import com.deadlyhunter.bloodarsenalreawakened.config.SyncedConfig;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.Map;
import java.util.function.Supplier;

public record SyncConfigPacket(Map<String, Object> values) {
    public static SyncConfigPacket current() {
        return new SyncConfigPacket(SyncedConfig.snapshot());
    }

    public static void encode(SyncConfigPacket packet, FriendlyByteBuf buf) {
        SyncedConfig.write(buf, packet.values());
    }

    public static SyncConfigPacket decode(FriendlyByteBuf buf) {
        return new SyncConfigPacket(SyncedConfig.read(buf));
    }

    public static void handle(SyncConfigPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.applyConfig(packet.values())));
        context.get().setPacketHandled(true);
    }
}
