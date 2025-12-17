package top.mramericanmike.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.jetbrains.annotations.Nullable;
import top.mramericanmike.SoundMuffler;
import top.mramericanmike.SoundMufflerRegistry;

public class SoundMufflerBlock extends BlockWithEntity {
    public SoundMufflerBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return createCodec(SoundMufflerBlock::new);
    }

    @Override
    public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new SoundMufflerBlockEntity(pos, state);
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        super.onPlaced(world, pos, state, placer, itemStack);
        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            SoundMuffler.LOGGER.debug("[Server] onPlaced muffler at {} in dimension {}",
                    pos, serverWorld.getRegistryKey().getValue());
            SoundMufflerRegistry registry = SoundMufflerRegistry.get(serverWorld);
            registry.add(serverWorld, pos);
        }
    }

    @Override
    public void onBroken(WorldAccess world, BlockPos pos, BlockState state) {
        if (!world.isClient() && world instanceof ServerWorld serverWorld) {
            SoundMuffler.LOGGER.debug("[Server] onBroken muffler at {} in dimension {}",
                    pos, serverWorld.getRegistryKey().getValue());
            SoundMufflerRegistry registry = SoundMufflerRegistry.get(serverWorld);
            registry.remove(serverWorld, pos);
        }

        super.onBroken(world, pos, state);
    }
}
