package com.deadlyhunter.bloodarsenalreawakened.network;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class ModNetwork {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            BARMain.id("main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private ModNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, SyncConfigPacket.class, SyncConfigPacket::encode, SyncConfigPacket::decode,
                SyncConfigPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(1, BloodMoonPacket.class, BloodMoonPacket::encode, BloodMoonPacket::decode,
                BloodMoonPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(2, SigilVisualsPacket.class, SigilVisualsPacket::encode, SigilVisualsPacket::decode,
                SigilVisualsPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(3, EclipsePacket.class, EclipsePacket::encode, EclipsePacket::decode,
                EclipsePacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(4, DiscoveryPacket.class, DiscoveryPacket::encode, DiscoveryPacket::decode,
                DiscoveryPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sendDiscoveries(ServerPlayer player, DiscoveryPacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void sendSigilVisuals(ServerPlayer player, SigilVisualsPacket packet) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), packet);
    }

    public static void sendSigilVisualsTo(ServerPlayer viewer, SigilVisualsPacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer), packet);
    }

    public static void sendBloodMoon(ServerPlayer player, boolean active) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new BloodMoonPacket(active));
    }

    public static void sendEclipse(ServerPlayer player, boolean active) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new EclipsePacket(active));
    }

    public static void syncConfig(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), SyncConfigPacket.current());
    }

    public static void syncConfig(MinecraftServer server) {
        SyncConfigPacket packet = SyncConfigPacket.current();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
        }
    }
}
