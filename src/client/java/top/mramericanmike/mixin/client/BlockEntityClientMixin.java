package top.mramericanmike.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.mramericanmike.SoundMufflerClient;
import top.mramericanmike.SoundMufflerClientRegistry;
import top.mramericanmike.block.SoundMufflerBlockEntity;

@Mixin(BlockEntity.class)
@Environment(EnvType.CLIENT)
public abstract class BlockEntityClientMixin {
    @Inject(method = "setWorld(Lnet/minecraft/world/World;)V", at = @At("TAIL"))
    private void onSetWorld(World world, CallbackInfo ci) {
        if (world == null || !world.isClient) {
            return;
        }

        if ((Object) this instanceof SoundMufflerBlockEntity soundMufflerBlockEntity) {
            RegistryKey<World> dimension = world.getRegistryKey();
            SoundMufflerClientRegistry.add(dimension, soundMufflerBlockEntity.getPos());
            SoundMufflerClient.LOGGER.debug("[Client Mixin] Sound muffler registered at {} in dimension {}", soundMufflerBlockEntity.getPos(), dimension.getValue());
        }
    }

    @Inject(method = "markRemoved", at = @At("TAIL"))
    private void onRemoved(CallbackInfo ci) {
        World world = ((BlockEntity) (Object) this).getWorld();

        if (world == null || !world.isClient) return;

        if ((Object) this instanceof SoundMufflerBlockEntity soundMufflerBlockEntity) {
            RegistryKey<World> dimension = world.getRegistryKey();
            SoundMufflerClientRegistry.remove(dimension, soundMufflerBlockEntity.getPos());
            SoundMufflerClient.LOGGER.debug("[Client Mixin] Sound muffler unregistered at {} in dimension {}", soundMufflerBlockEntity.getPos(), dimension.getValue());
        }
    }
}