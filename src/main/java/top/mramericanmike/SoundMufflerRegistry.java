package top.mramericanmike;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

import java.util.*;

public class SoundMufflerRegistry extends PersistentState {

    private final Map<RegistryKey<World>, Set<BlockPos>> mufflerPositions = new HashMap<>();

    public static SoundMufflerRegistry get(ServerWorld world) {
        return world.getPersistentStateManager()
                .getOrCreate(getType(world.getRegistryKey()), "soundmuffler_mufflers");
    }

    private static Type<SoundMufflerRegistry> getType(RegistryKey<World> dimension) {
        return new Type<>(
                SoundMufflerRegistry::new,
                (nbt, registryLookup) -> fromNbt(nbt, registryLookup, dimension),
                null
        );
    }

    private static SoundMufflerRegistry fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup,
                                                RegistryKey<World> dimension) {
        SoundMufflerRegistry registry = new SoundMufflerRegistry();
        NbtCompound dimensionsNbt = nbt.getCompound("Dimensions");

        dimensionsNbt.getKeys().forEach(dimKey -> {
            RegistryKey<World> dim = RegistryKey.of(RegistryKeys.WORLD, Identifier.of(dimKey));
            NbtList list = dimensionsNbt.getList(dimKey, NbtElement.COMPOUND_TYPE);
            Set<BlockPos> positions = new HashSet<>();

            for (NbtElement element : list) {
                NbtCompound posTag = (NbtCompound) element;
                positions.add(new BlockPos(
                        posTag.getInt("X"),
                        posTag.getInt("Y"),
                        posTag.getInt("Z")
                ));
            }

            registry.mufflerPositions.put(dim, positions);
        });

        return registry;
    }

    public void add(ServerWorld world, BlockPos pos) {
        mufflerPositions.computeIfAbsent(world.getRegistryKey(), k -> new HashSet<>())
                .add(pos.toImmutable());
        markDirty();
        SoundMuffler.LOGGER.debug("[Server] Adding muffler to registry at {} in dimension {}", pos, world.getRegistryKey().getValue());
    }

    public void remove(ServerWorld world, BlockPos pos) {
        Set<BlockPos> worldMufflers = mufflerPositions.get(world.getRegistryKey());
        if (worldMufflers != null) {
            worldMufflers.remove(pos);
            markDirty();
            SoundMuffler.LOGGER.debug("[Server] Removing muffler at {} in dimension {}", pos, world.getRegistryKey().getValue());
        }
    }

    public Set<BlockPos> getMufflerPositions(RegistryKey<World> dimension) {
        return new HashSet<>(mufflerPositions.getOrDefault(dimension, Collections.emptySet()));
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound dimensionsNbt = new NbtCompound();
        mufflerPositions.forEach((dim, positions) -> {
            NbtList list = new NbtList();
            for (BlockPos pos : positions) {
                NbtCompound posTag = new NbtCompound();
                posTag.putInt("X", pos.getX());
                posTag.putInt("Y", pos.getY());
                posTag.putInt("Z", pos.getZ());
                list.add(posTag);
            }
            dimensionsNbt.put(dim.getValue().toString(), list);
        });
        nbt.put("Dimensions", dimensionsNbt);
        return nbt;
    }
}