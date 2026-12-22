package org.xaltar.xaloptimizer.feature;

import java.util.Arrays;

/**
 * Cache direct-mapped de booléens validés par un tampon de frame (par ex.
 * {@code Minecraft.getFrameTimeNs()}) : aucune remise à zéro, une entrée dont le
 * tampon ne correspond plus est simplement ignorée.
 */
public final class FrameBooleanCache {
    private static final long NONE = Long.MIN_VALUE;
    private final long[] keys;
    private final long[] stamps;
    private final boolean[] values;
    private final int mask;

    public FrameBooleanCache(int capacity) {
        int size = Integer.highestOneBit(Math.max(2, capacity) - 1) << 1;
        this.keys = new long[size];
        this.stamps = new long[size];
        this.values = new boolean[size];
        this.mask = size - 1;
        Arrays.fill(this.keys, NONE);
    }

    private int slot(long key) {
        long mixed = key * 0x9E3779B97F4A7C15L;
        return (int) (mixed >>> 32) & mask;
    }

    /** {@code -1} inconnu, {@code 0} faux, {@code 1} vrai pour ce tampon. */
    public int get(long key, long stamp) {
        int slot = slot(key);
        if (keys[slot] != key || stamps[slot] != stamp) {
            return -1;
        }
        return values[slot] ? 1 : 0;
    }

    public void put(long key, long stamp, boolean value) {
        int slot = slot(key);
        keys[slot] = key;
        stamps[slot] = stamp;
        values[slot] = value;
    }
}
