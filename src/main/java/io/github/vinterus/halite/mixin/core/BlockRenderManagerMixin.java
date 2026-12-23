package io.github.vinterus.halite.mixin.core;

import io.github.vinterus.halite.client.render.chunk.compile.LightEmission;
import net.minecraft.block.Block;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.world.BlockView;
import net.modificationstation.stationapi.api.world.BlockStateView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Remembers, per thread, the emission of the block being rendered; see {@link LightEmission}. */
@Mixin(BlockRenderManager.class)
public abstract class BlockRenderManagerMixin {
    @Shadow private BlockView blockView;

    @Inject(method = "render(Lnet/minecraft/block/Block;III)Z", at = @At("HEAD"))
    private void halite$rememberEmission(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        LightEmission.set(this.blockView instanceof BlockStateView view
                ? view.getBlockState(x, y, z).getLuminance()
                : Block.BLOCKS_LIGHT_LUMINANCE[block.id]);
    }
}
