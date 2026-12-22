package org.xaltar.xaloptimizer.feature;

import java.util.Arrays;

/** Cache direct-mapped de flottants validés par un tampon de frame (cooldowns GUI). */
public final class FloatFrameCache {
    public static final float MISS = Float.NaN;
    private static final long NONE = Long.MIN_VALUE;
    private final long[] keys;
    private final long[] stamps;
    private final float[] values;
    private final int mask;

    public FloatFrameCache(int capacity) {
        int size = Integer.highestOneBit(Math.max(2, capacity) - 1) << 1;
        keys = new long[size];
        stamps = new long[size];
        values = new float[size];
        mask = size - 1;
        Arrays.fill(keys, NONE);
    }

    private int slot(long key) {
        return (int) ((key * 0x9E3779B97F4A7C15L) >>> 32) & mask;
    }

    public float get(long key, long stamp) {
        int slot = slot(key);
        if (keys[slot] != key || stamps[slot] != stamp) {
            return MISS;
        }
        return values[slot];
    }

    public void put(long key, long stamp, float value) {
        int slot = slot(key);
        keys[slot] = key;
        stamps[slot] = stamp;
        values[slot] = value;
    }

    /** Clé combinant l'identité de l'objet et un flottant (partialTick). */
    public static long key(Object object, float value) {
        return ((long) System.identityHashCode(object) << 32) ^ (Float.floatToRawIntBits(value) & 0xFFFFFFFFL);
    }
}
