package top.mramericanmike.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public class ModPackets {
    public static void registerS2CPackets() {
        PayloadTypeRegistry.playS2C().register(
                SyncMufflersS2CPacket.ID,
                SyncMufflersS2CPacket.CODEC
        );
    }
}