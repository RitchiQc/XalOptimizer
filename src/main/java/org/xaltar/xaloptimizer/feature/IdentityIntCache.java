package org.xaltar.xaloptimizer.feature;

import java.util.Arrays;

/**
 * Cache direct-mapped de largeurs entières indexées par (propriétaire, clé) en
 * identité d'objet — aucune allocation par lecture. Utilisé pour mémoriser
 * {@code Font.width(FormattedCharSequence)} : les {@code MutableComponent}
 * conservent leur séquence d'ordre visuel, l'identité est donc stable d'une frame
 * à l'autre.
 */
public final class IdentityIntCache {
    private static final int MISS = Integer.MIN_VALUE;
    private final Object[] owners;
    private final Object[] keys;
    private final int[] values;
    private final int mask;
    private int size;

    public IdentityIntCache(int capacity) {
        int length = Integer.highestOneBit(Math.max(2, capacity) - 1) << 1;
        this.owners = new Object[length];
        this.keys = new Object[length];
        this.values = new int[length];
        Arrays.fill(this.values, MISS);
        this.mask = length - 1;
    }

    /** Largeur mémorisée, ou {@code -1} si absente. */
    public synchronized int get(Object owner, Object key) {
        if (owner == null || key == null) {
            return -1;
        }
        int slot = slot(owner, key);
        if (owners[slot] != owner || keys[slot] != key) {
            return -1;
        }
        int value = values[slot];
        return value == MISS ? -1 : value;
    }

    public synchronized void put(Object owner, Object key, int value) {
        if (owner == null || key == null || value < 0) {
            return;
        }
        int slot = slot(owner, key);
        if (values[slot] == MISS) {
            size++;
        }
        owners[slot] = owner;
        keys[slot] = key;
        values[slot] = value;
    }

    public synchronized int size() {
        return size;
    }

    public synchronized void clear() {
        Arrays.fill(owners, null);
        Arrays.fill(keys, null);
        Arrays.fill(values, MISS);
        size = 0;
    }

    private int slot(Object owner, Object key) {
        int hash = System.identityHashCode(owner) * 31 + System.identityHashCode(key);
        hash ^= hash >>> 16;
        return hash & mask;
    }
}
