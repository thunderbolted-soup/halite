package io.github.vinterus.halite.mixin.compat.stationapi;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.modificationstation.stationapi.impl.world.chunk.ChunkSection;
import net.modificationstation.stationapi.impl.world.chunk.FlattenedChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

/**
 * An empty section is created by whoever writes to it first: the game thread placing a block, or a light thread
 * (Shineko) lighting the air. When both do it at once, the later one used to replace the earlier one's section and
 * the block in it was gone. Now the first section stays and the other thread carries on with that one.
 *
 * <p>Only the store is changed, so looking up a section that exists costs what it always did. The exchange also
 * publishes the finished section: its sky light is filled after the constructor, and must be visible with it.
 *
 * <p>A StationAPI that fixes this itself has no such store any more, and then there is nothing to change.
 */
@Mixin(value = FlattenedChunk.class, remap = false)
public abstract class FlattenedChunkMixin {
    @Unique
    private static final VarHandle halite$SECTION = MethodHandles.arrayElementVarHandle(ChunkSection[].class);

    @Redirect(method = "getOrCreateSection", require = 0, expect = 0, at = @At(value = "FIELD", args = "array=set",
            target = "Lnet/modificationstation/stationapi/impl/world/chunk/FlattenedChunk;sections:[Lnet/modificationstation/stationapi/impl/world/chunk/ChunkSection;"))
    private void halite$keepFirstSection(ChunkSection[] sections, int index, ChunkSection created, @Local LocalRef<ChunkSection> result) {
        ChunkSection first = (ChunkSection) halite$SECTION.compareAndExchange(sections, index, (ChunkSection) null, created);
        if (first != null) {
            result.set(first);
        }
    }
}
