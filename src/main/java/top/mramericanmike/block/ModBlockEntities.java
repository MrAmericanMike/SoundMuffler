package top.mramericanmike.block;

import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import top.mramericanmike.SoundMuffler;

public class ModBlockEntities {
    public static final BlockEntityType<SoundMufflerBlockEntity> SOUND_MUFFLER =
            Registry.register(
                    Registries.BLOCK_ENTITY_TYPE,
                    Identifier.of(SoundMuffler.MOD_ID, "sound_muffler"),
                    BlockEntityType.Builder.create(
                            SoundMufflerBlockEntity::new,
                            ModBlocks.SOUND_MUFFLER_BLOCK
                    ).build()
            );

    public static void registerBlockEntities() {
        SoundMuffler.LOGGER.info("Registering Mod Block Entities");
    }
}
