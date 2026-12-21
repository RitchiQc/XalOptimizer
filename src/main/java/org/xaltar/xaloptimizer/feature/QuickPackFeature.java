package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.config.XalConfig;
import org.xaltar.xallib.feature.Feature;
import org.xaltar.xallib.metrics.MetricsRegistry;

/** Faster resource and data pack ZIP listings using a sorted entry index. */
public final class QuickPackFeature implements Feature {
    public static final String KEY = "quickPackLoad";

    private final XalConfig config;
    private final MetricsRegistry metrics;
    private volatile boolean active;

    public QuickPackFeature(XalConfig config, MetricsRegistry metrics) {
        this.config = config;
        this.metrics = metrics;
    }

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Index resource and data pack ZIP entries for faster listings";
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

    public void recordCall() {
        metrics.recordCall(KEY);
    }
}
