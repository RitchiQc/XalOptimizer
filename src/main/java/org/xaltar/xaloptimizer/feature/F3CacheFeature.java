package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.config.XalConfig;
import org.xaltar.xallib.feature.Feature;
import org.xaltar.xallib.metrics.MetricsRegistry;

/**
 * Caches the F3 debug screen lines between refreshes instead of recomputing every entry each frame.
 *
 * <p>Available on Minecraft 1.21.11 to 26.3. The 26.4 debug screen rewrite is not supported yet.</p>
 */
public final class F3CacheFeature implements Feature {
    public static final String KEY = "f3Cache";
    private static final long NANOS_PER_MILLI = 1_000_000L;

    private final XalConfig config;
    private final MetricsRegistry metrics;
    private volatile boolean active;

    public F3CacheFeature(XalConfig config, MetricsRegistry metrics) {
        this.config = config;
        this.metrics = metrics;
    }

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Cache the F3 debug screen between refreshes";
    }

    @Override
    public void enable() {
        active = true;
    }

    @Override
    public void disable() {
        active = false;
    }

    public boolean active() {
        return active;
    }

    /** Refresh interval in nanoseconds, read from the {@code f3CacheMs} config key. */
    public long intervalNanos() {
        return config.getInt("f3CacheMs") * NANOS_PER_MILLI;
    }

    public void recordCacheHit() {
        metrics.recordCall(KEY);
    }
}
