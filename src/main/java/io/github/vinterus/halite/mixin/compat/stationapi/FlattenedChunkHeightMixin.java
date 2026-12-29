package io.github.vinterus.halite.mixin.compat.stationapi;

import net.minecraft.world.chunk.Chunk;
import net.modificationstation.stationapi.impl.world.chunk.FlattenedChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * A block placed or taken can change how far down the sky reaches. The game writes the new sky light of that column
 * itself and asks for the column to be drawn anew, but names it by its place inside the chunk, so that the column of
 * the chunk at the origin is rebuilt instead (vanilla does the same, and StationAPI kept it). No lighting mod sees a
 * change in what is already written, so nobody else asks for these sections.
 *
 * <p>A number outside the chunk is left as it is: a StationAPI that names the column by its place in the world needs
 * nothing from here.
 */
@Mixin(value = FlattenedChunk.class, remap = false)
public abstract class FlattenedChunkHeightMixin {
    @ModifyArg(method = "updateHeightMap", require = 0, expect = 0, index = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;setBlocksDirty(IIII)V", remap = true))
    private int halite$columnX(int x) {
        return x >= 0 && x < 16 ? (((Chunk) (Object) this).x << 4) + x : x;
    }

    @ModifyArg(method = "updateHeightMap", require = 0, expect = 0, index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;setBlocksDirty(IIII)V", remap = true))
    private int halite$columnZ(int z) {
        return z >= 0 && z < 16 ? (((Chunk) (Object) this).z << 4) + z : z;
    }
}
