package io.github.vinterus.halite.mixin.core;

import io.github.vinterus.halite.client.render.chunk.compile.LightEmission;
import net.minecraft.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Replaces StationAPI's shared emission value with this thread's own, see {@link LightEmission}. The priority is
 * above the default so this runs after StationAPI has substituted its value.
 */
@Mixin(value = Block.class, priority = 1500)
public abstract class BlockMixin {
    @ModifyArg(method = "getLuminance(Lnet/minecraft/world/BlockView;III)F", index = 3, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/BlockView;getNaturalBrightness(IIII)F"))
    private int halite$ownThreadEmission(int shared) {
        int own = LightEmission.get();
        return own < 0 ? shared : own;
    }
}
