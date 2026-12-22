package org.xaltar.xaloptimizer.feature;

import java.util.Arrays;

/**
 * Cache direct-mapped des couleurs de lumière calculées pour les particules.
 * Vidé à chaque tick client : une particule qui reste dans le même bloc réutilise
 * la valeur au lieu de refaire une recherche de lumière.
 */
public final class ParticleLightCache {
    /** Valeur renvoyée quand la clé n'est pas en cache. */
    public static final int MISS = Integer.MIN_VALUE;
    private static final long EMPTY = Long.MIN_VALUE;

    private final long[] keys;
    private final int[] values;
    private final int mask;

    public ParticleLightCache(int capacity) {
        int size = Integer.highestOneBit(Math.max(2, capacity) - 1) << 1;
        this.keys = new long[size];
        this.values = new int[size];
        this.mask = size - 1;
        Arrays.fill(this.keys, EMPTY);
    }

    private int slot(long key) {
        long mixed = key * 0x9E3779B97F4A7C15L;
        return (int) (mixed >>> 32) & mask;
    }

    /** Valeur en cache pour cette clé, ou {@link #MISS}. */
    public int get(long key) {
        int slot = slot(key);
        return keys[slot] == key ? values[slot] : MISS;
    }

    public void put(long key, int value) {
        int slot = slot(key);
        keys[slot] = key;
        values[slot] = value;
    }

    public void clear() {
        Arrays.fill(keys, EMPTY);
    }

    public int capacity() {
        return keys.length;
    }
}
