package top.mramericanmike;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.mramericanmike.block.ModBlockEntities;
import top.mramericanmike.block.ModBlocks;
import top.mramericanmike.network.ModPackets;
import top.mramericanmike.network.SyncMufflersS2CPacket;

import java.util.Map;
import java.util.Set;

public class SoundMuffler implements ModInitializer {
    public static final String MOD_ID = "soundmuffler";
    public static final String MOD_NAME = "SoundMuffler";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    @Override
    public void onInitialize() {
        LOGGER.info("SoundMuffler onInitialize");
        ModPackets.registerS2CPackets();
        ModBlocks.registerBlocks();
        ModBlockEntities.registerBlockEntities();
        ModCreativeTab.registerCreativeTab();

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            ServerWorld world = (ServerWorld) player.getWorld();
            SoundMufflerRegistry registry = SoundMufflerRegistry.get(world);

            Set<BlockPos> positions = registry.getMufflerPositions(world.getRegistryKey());
            if (!positions.isEmpty()) {
                SyncMufflersS2CPacket packet = new SyncMufflersS2CPacket(
                        Map.of(world.getRegistryKey(), positions)
                );
                ServerPlayNetworking.send(player, packet);
            }
        });

    }
}