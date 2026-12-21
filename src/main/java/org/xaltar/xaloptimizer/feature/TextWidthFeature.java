package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.config.XalConfig;
import org.xaltar.xallib.feature.Feature;
import org.xaltar.xallib.metrics.MetricsRegistry;

/** Caches {@code Font.width(String)} results until the next resource reload. */
public final class TextWidthFeature implements Feature {
    public static final String KEY = "textWidthCache";

    private final XalConfig config;
    private final MetricsRegistry metrics;
    private volatile boolean active;
    private volatile TextWidthCache cache;

    public TextWidthFeature(XalConfig config, MetricsRegistry metrics) {
        this.config = config;
        this.metrics = metrics;
    }

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Cache text width measurements";
    }

    @Override
    public void enable() {
        cache = new TextWidthCache(config.getInt("textWidthCacheSize"));
        active = true;
    }

    @Override
    public void disable() {
        active = false;
        invalidate();
        cache = null;
    }

    public boolean active() {
        return active;
    }

    public TextWidthCache cache() {
        return cache;
    }

    public void recordHit() {
        metrics.recordCall(KEY);
    }

    public void invalidate() {
        TextWidthCache current = cache;
        if (current != null) {
            current.invalidate();
        }
    }
}
