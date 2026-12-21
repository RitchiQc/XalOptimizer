package org.xaltar.xaloptimizer.feature;

import java.util.IdentityHashMap;
import java.util.Map;

/** Timed cache of per-entry recordings keyed by object identity. */
public final class F3EntryCache<T> {
    private final Map<Object, T> entries = new IdentityHashMap<>();
    private long timestampNanos;
    private long version = Long.MIN_VALUE;
    private boolean populated;

    /**
     * Returns {@code true} when the current cache cycle is still fresh. Otherwise starts a new
     * cycle (clearing previous recordings) and returns {@code false}.
     */
    public boolean isFreshCycle(long nowNanos, long intervalNanos, long currentVersion) {
        if (populated
                && version == currentVersion
                && intervalNanos > 0
                && nowNanos - timestampNanos < intervalNanos) {
            return true;
        }
        entries.clear();
        populated = false;
        timestampNanos = nowNanos;
        version = currentVersion;
        return false;
    }

    public T get(Object key) {
        return entries.get(key);
    }

    public void put(Object key, T value) {
        entries.put(key, value);
        populated = true;
    }

    public int size() {
        return entries.size();
    }

    public void invalidate() {
        entries.clear();
        populated = false;
        timestampNanos = 0L;
        version = Long.MIN_VALUE;
    }
}
