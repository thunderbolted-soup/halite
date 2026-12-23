package io.github.vinterus.halite.client.render.chunk.compile;

/**
 * The light emitted by the block state each thread is currently rendering.
 *
 * <p>StationAPI keeps this value in one static field that every block render writes and {@code Block.getLuminance}
 * reads back. With several threads meshing at once, a block could pick up the emission of a torch or glowstone being
 * rendered on another thread and come out as a bright square. Keeping it per thread removes the race.
 */
public final class LightEmission {
    private static final ThreadLocal<int[]> VALUE = ThreadLocal.withInitial(() -> new int[]{-1});

    private LightEmission() {
    }

    public static void set(int emission) {
        VALUE.get()[0] = emission;
    }

    /** The emission set by the last block render on this thread, or -1 if this thread has not rendered a block. */
    public static int get() {
        return VALUE.get()[0];
    }
}
