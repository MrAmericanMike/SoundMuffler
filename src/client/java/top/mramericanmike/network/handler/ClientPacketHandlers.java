package top.mramericanmike.network.handler;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import top.mramericanmike.SoundMufflerClient;
import top.mramericanmike.SoundMufflerClientRegistry;
import top.mramericanmike.network.SyncMufflersS2CPacket;

public class ClientPacketHandlers {
    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(
                SyncMufflersS2CPacket.ID,
                (payload, context) -> {
                    if (payload.positionsByDimension() == null) {
                        SoundMufflerClient.LOGGER.warn("[Client] Received null positions in sync packet");
                        return;
                    }
                    try {
                        SoundMufflerClientRegistry.clear();
                        payload.positionsByDimension().forEach((dimension, positions) -> {
                            positions.forEach(pos -> {
                                SoundMufflerClientRegistry.add(dimension, pos);
                                SoundMufflerClient.LOGGER.debug("[Client] Added muffler at {} in dimension {}", pos, dimension.getValue());
                            });
                        });
                    } catch (Exception e) {
                        SoundMufflerClient.LOGGER.error("[Client] Error handling muffler sync packet", e);
                    }
                }
        );
    }
}