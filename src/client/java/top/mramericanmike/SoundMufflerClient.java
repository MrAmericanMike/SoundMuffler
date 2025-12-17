package top.mramericanmike;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.mramericanmike.network.handler.ClientPacketHandlers;

public class SoundMufflerClient implements ClientModInitializer {
    public static final String MOD_ID = "soundmuffler";
    public static final String MOD_NAME = "SoundMufflerClient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    @Override
    public void onInitializeClient() {
        LOGGER.info("SoundMuffler client initialized!");
        ClientPacketHandlers.register();
    }
}