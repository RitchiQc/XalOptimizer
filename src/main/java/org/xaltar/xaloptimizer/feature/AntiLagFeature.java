package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.config.XalConfig;
import org.xaltar.xallib.feature.Feature;
import org.xaltar.xallib.metrics.MetricsRegistry;
import org.xaltar.xaloptimizer.latency.VulkanAntiLag264;

/** AMD Anti-Lag 2 low latency on the Vulkan renderer (Minecraft 26.4+). */
public final class AntiLagFeature implements Feature {
    public static final String KEY = "antilag2";

    private final XalConfig config;
    private final MetricsRegistry metrics;
    private volatile boolean active;

    public AntiLagFeature(XalConfig config, MetricsRegistry metrics) {
        this.config = config;
        this.metrics = metrics;
    }

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "AMD Anti-Lag 2 on Vulkan";
    }

    @Override
    public void enable() {
        active = true;
    }

    @Override
    public void disable() {
        active = false;
        VulkanAntiLag264.disable();
    }

    public boolean active() {
        return active;
    }

    public void recordCall() {
        metrics.recordCall(KEY);
    }
}
