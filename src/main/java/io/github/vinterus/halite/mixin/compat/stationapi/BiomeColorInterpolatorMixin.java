package io.github.vinterus.halite.mixin.compat.stationapi;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.biome.source.BiomeSource;
import net.modificationstation.stationapi.impl.worldgen.BiomeColorInterpolator;
import org.spongepowered.asm.mixin.Mixin;

/**
 * StationAPI's grass and leaf tint comes from one static interpolator each, which caches the four corner colours of
 * the last cell it was asked about. Threads meshing different cells would overwrite each other's corners, so they
 * take turns; a lookup is a few reads when the cell is cached.
 */
@Mixin(value = BiomeColorInterpolator.class, remap = false)
public abstract class BiomeColorInterpolatorMixin {
    @WrapMethod(method = "getColor")
    private int halite$oneThreadAtATime(BiomeSource source, double x, double z, Operation<Integer> original) {
        synchronized (this) {
            return original.call(source, x, z);
        }
    }
}
