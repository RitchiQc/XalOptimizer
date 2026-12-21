package org.xaltar.xaloptimizer.feature;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Stores the two F3 debug line lists between refresh intervals. */
public final class F3LineCache {
    public enum Side {
        PRIMARY,
        SECONDARY
    }

    private final Map<Side, List<String>> lines = new EnumMap<>(Side.class);
    private long timestampNanos;
    private long version = Long.MIN_VALUE;
    private boolean complete;

    /** Returns true when a complete snapshot exists, is recent enough and matches the entry version. */
    public boolean isValid(long nowNanos, long intervalNanos, long currentVersion) {
        return complete
                && version == currentVersion
                && intervalNanos > 0
                && nowNanos - timestampNanos < intervalNanos;
    }

    /** Starts a refresh cycle: previous lines are dropped and the version is recorded. */
    public void beginRefresh(long nowNanos, long currentVersion) {
        lines.clear();
        complete = false;
        timestampNanos = nowNanos;
        version = currentVersion;
    }

    /** Captures an immutable copy of one side of the debug screen. */
    public void capture(Side side, List<String> source) {
        lines.put(side, List.copyOf(source));
        complete = lines.size() >= Side.values().length;
    }

    public List<String> get(Side side) {
        return lines.getOrDefault(side, List.of());
    }

    public void invalidate() {
        lines.clear();
        complete = false;
        timestampNanos = 0L;
        version = Long.MIN_VALUE;
    }
}
