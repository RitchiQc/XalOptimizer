package org.xaltar.xaloptimizer.feature;

import java.util.Arrays;

/**
 * Cache direct-mapped de valeurs indexées par (propriétaire, clé, x/y, couleurs,
 * drapeaux) — aucune allocation par lecture, les composantes de la clé sont
 * comparées dans des tableaux parallèles. Utilisé pour mémoriser les
 * {@code Font.PreparedText} d'une frame à l'autre.
 */
public final class PreparedTextCache<V> {
    private final Object[] owners;
    private final Object[] keys;
    private final long[] sigHi;
    private final long[] sigLo;
    private final int[] flags;
    private final Object[] values;
    private final int mask;
    private final boolean identityKeys;
    private int size;

    public PreparedTextCache(int capacity, boolean identityKeys) {
        int length = Integer.highestOneBit(Math.max(2, capacity) - 1) << 1;
        this.owners = new Object[length];
        this.keys = new Object[length];
        this.sigHi = new long[length];
        this.sigLo = new long[length];
        this.flags = new int[length];
        this.values = new Object[length];
        this.mask = length - 1;
        this.identityKeys = identityKeys;
    }

    public synchronized V get(Object owner, Object key, long hi, long lo, int flag) {
        if (owner == null || key == null) {
            return null;
        }
        int slot = slot(owner, key, hi, lo, flag);
        if (owners[slot] != owner || sigHi[slot] != hi || sigLo[slot] != lo || flags[slot] != flag) {
            return null;
        }
        Object stored = keys[slot];
        if (stored != key && (identityKeys || stored == null || !stored.equals(key))) {
            return null;
        }
        @SuppressWarnings("unchecked")
        V value = (V) values[slot];
        return value;
    }

    public synchronized void put(Object owner, Object key, long hi, long lo, int flag, V value) {
        if (owner == null || key == null || value == null) {
            return;
        }
        int slot = slot(owner, key, hi, lo, flag);
        if (values[slot] == null) {
            size++;
        }
        owners[slot] = owner;
        keys[slot] = key;
        sigHi[slot] = hi;
        sigLo[slot] = lo;
        flags[slot] = flag;
        values[slot] = value;
    }

    public synchronized int size() {
        return size;
    }

    public synchronized void clear() {
        Arrays.fill(owners, null);
        Arrays.fill(keys, null);
        Arrays.fill(values, null);
        size = 0;
    }

    private int slot(Object owner, Object key, long hi, long lo, int flag) {
        int hash = System.identityHashCode(owner) * 31 + (identityKeys ? System.identityHashCode(key) : key.hashCode());
        hash = hash * 31 + (int) (hi ^ (hi >>> 32));
        hash = hash * 31 + (int) (lo ^ (lo >>> 32));
        hash = hash * 31 + flag;
        hash ^= hash >>> 16;
        return hash & mask;
    }
}
