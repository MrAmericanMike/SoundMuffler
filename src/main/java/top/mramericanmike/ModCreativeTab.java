package top.mramericanmike;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import top.mramericanmike.block.ModBlocks;

public class ModCreativeTab {

    public static final ItemGroup MOD_CREATIVE_TAB = Registry.register(Registries.ITEM_GROUP,
            Identifier.of(SoundMuffler.MOD_ID, "soundmuffler"),
            FabricItemGroup.builder().icon(
                            () -> new ItemStack(ModBlocks.SOUND_MUFFLER_BLOCK.asItem()))
                    .displayName(Text.translatable("itemgroup.soundmuffler"))
                    .entries((displayContext, entries) -> {
                        entries.add(ModBlocks.SOUND_MUFFLER_BLOCK);
                    })
                    .build()
    );


    public static void registerCreativeTab() {
        SoundMuffler.LOGGER.info("Registering Mod Creative Tab");
    }
}
