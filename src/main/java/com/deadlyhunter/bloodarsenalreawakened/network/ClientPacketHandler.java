package com.deadlyhunter.bloodarsenalreawakened.network;

import com.deadlyhunter.bloodarsenalreawakened.client.ClientEclipseEffects;
import com.deadlyhunter.bloodarsenalreawakened.client.ClientSigilEffects;
import com.deadlyhunter.bloodarsenalreawakened.client.SigilVisualState;
import com.deadlyhunter.bloodarsenalreawakened.client.book.BloodGuide;
import com.deadlyhunter.bloodarsenalreawakened.client.book.GuideDiscoveries;
import com.deadlyhunter.bloodarsenalreawakened.config.SyncedConfig;

import java.util.Map;

public final class ClientPacketHandler {
    private ClientPacketHandler() {}

    public static void setSigilVisuals(SigilVisualsPacket packet) {
        SigilVisualState.set(packet.entityId(), packet.wings(), packet.halo(), packet.charge());
    }

    public static void setBloodMoon(boolean active) {
        ClientSigilEffects.setBloodMoon(active);
    }

    public static void setEclipse(boolean active) {
        ClientEclipseEffects.setEclipse(active);
    }

    public static void addDiscoveries(DiscoveryPacket packet) {
        GuideDiscoveries.add(packet.keys(), packet.fresh());
    }

    public static void applyConfig(Map<String, Object> values) {
        SyncedConfig.apply(values);
        BloodGuide.invalidate();
    }
}
