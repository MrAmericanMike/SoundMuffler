package top.mramericanmike;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Environment(EnvType.CLIENT)
public final class SoundMufflerClientRegistry {
    private static final Map<RegistryKey<World>, Set<BlockPos>> MUFFLERS = new HashMap<>();

    public static void add(RegistryKey<World> dimension, BlockPos pos) {
        MUFFLERS.computeIfAbsent(dimension, k -> new HashSet<>())
                .add(pos.toImmutable());
        SoundMufflerClient.LOGGER.debug("[Client] Added muffler at {} in dimension {}", pos, dimension.getValue());
    }

    public static void remove(RegistryKey<World> dimension, BlockPos pos) {
        Set<BlockPos> positions = MUFFLERS.get(dimension);
        if (positions != null) {
            positions.remove(pos);
            SoundMufflerClient.LOGGER.debug("[Client] Removed muffler at {} in dimension {}", pos, dimension.getValue());
        }
    }

    public static void clear() {
        MUFFLERS.clear();
        SoundMufflerClient.LOGGER.debug("[Client] Cleared all mufflers");
    }

    public static double closestDistance(RegistryKey<World> dimension, Vec3d soundPos) {
        Set<BlockPos> positions = MUFFLERS.get(dimension);
        if (positions == null || positions.isEmpty()) {
            return -1;
        }

        double closest = Double.MAX_VALUE;
        for (BlockPos pos : positions) {
            double d = pos.toCenterPos().distanceTo(soundPos);
            if (d < closest) {
                closest = d;
            }
        }
        return closest == Double.MAX_VALUE ? -1 : closest;
    }
}
