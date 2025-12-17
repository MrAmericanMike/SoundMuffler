package top.mramericanmike.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public record SyncMufflersS2CPacket(Map<RegistryKey<World>, Set<BlockPos>> positionsByDimension)
        implements CustomPayload {

    public static final CustomPayload.Id<SyncMufflersS2CPacket> ID =
            new CustomPayload.Id<>(Identifier.of("soundmuffler", "sync_mufflers"));

    public static final PacketCodec<PacketByteBuf, SyncMufflersS2CPacket> CODEC = new PacketCodec<>() {
        @Override
        public void encode(PacketByteBuf buf, SyncMufflersS2CPacket packet) {
            buf.writeMap(
                    packet.positionsByDimension,
                    (b, key) -> b.writeIdentifier(key.getValue()),
                    (b, positions) -> {
                        b.writeCollection(positions, (buf1, pos) -> {
                            buf1.writeBlockPos(pos);
                        });
                    }
            );
        }

        @Override
        public SyncMufflersS2CPacket decode(PacketByteBuf buf) {
            Map<RegistryKey<World>, Set<BlockPos>> map = buf.readMap(
                    b -> RegistryKey.of(RegistryKeys.WORLD, b.readIdentifier()),
                    b -> b.readCollection(HashSet::new, byteBuf -> byteBuf.readBlockPos())
            );
            return new SyncMufflersS2CPacket(Collections.unmodifiableMap(map));
        }
    };

    public static void register() {
        PayloadTypeRegistry.playS2C().register(ID, CODEC);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}