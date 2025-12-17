package top.mramericanmike.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.mramericanmike.SoundMufflerClient;
import top.mramericanmike.SoundMufflerClientRegistry;

@Environment(EnvType.CLIENT)
@Mixin(SoundSystem.class)
public abstract class SoundSystemMixin {
    private static final double MUFFLER_RADIUS = 9.0;
    private static final float MIN_VOLUME_FACTOR = 0.025f;

    @Redirect(
            method = "play(Lnet/minecraft/client/sound/SoundInstance;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/sound/SoundInstance;getVolume()F"
            )
    )
    private float soundmuffler$modifyVolume(SoundInstance soundInstance) {
        try {
            float originalVolume = soundInstance.getVolume();
            if (originalVolume <= 0) {
                return originalVolume;
            }

            if (soundInstance.getX() == 0 && soundInstance.getY() == 0 && soundInstance.getZ() == 0) {
                return originalVolume;
            }

            ClientWorld world = MinecraftClient.getInstance().world;
            if (world == null) {
                return originalVolume;
            }

            RegistryKey<World> dimension = world.getRegistryKey();
            Vec3d soundPos = new Vec3d(soundInstance.getX(), soundInstance.getY(), soundInstance.getZ());
            double distance = SoundMufflerClientRegistry.closestDistance(dimension, soundPos);

            if (distance < 0 || distance > MUFFLER_RADIUS) {
                return originalVolume;
            }

            float volumeMultiplier = calculateVolumeMultiplier(distance);
            return originalVolume * volumeMultiplier;

        } catch (Exception e) {
            SoundMufflerClient.LOGGER.error("Error in volume modification", e);
            return soundInstance.getVolume();
        }
    }

    private float calculateVolumeMultiplier(double distance) {
        if (distance <= 1.0) {
            return (float) (distance * MIN_VOLUME_FACTOR);
        }
        double normalizedDistance = (distance - 1) / (MUFFLER_RADIUS - 1);
        return (float) (MIN_VOLUME_FACTOR +
                (1.0f - MIN_VOLUME_FACTOR) * Math.pow(normalizedDistance, 2));
    }
}