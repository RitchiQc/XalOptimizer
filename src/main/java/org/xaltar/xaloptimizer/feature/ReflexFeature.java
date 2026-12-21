package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.config.XalConfig;
import org.xaltar.xallib.feature.Feature;
import org.xaltar.xallib.metrics.MetricsRegistry;
import org.xaltar.xaloptimizer.latency.VulkanReflex;

/** NVIDIA Reflex low latency on the Vulkan renderer (Minecraft 26.2+, NVIDIA GPUs). */
public final class ReflexFeature implements Feature {
    public static final String KEY = "reflex";

    private final XalConfig config;
    private final MetricsRegistry metrics;
    private volatile boolean active;

    public ReflexFeature(XalConfig config, MetricsRegistry metrics) {
        this.config = config;
        this.metrics = metrics;
    }

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "NVIDIA Reflex on Vulkan";
    }

    @Override
    public void enable() {
        active = true;
    }

    @Override
    public void disable() {
        active = false;
        VulkanReflex.disable();
    }

    public boolean active() {
        return active;
    }

    public void recordCall() {
        metrics.recordCall(KEY);
    }
}
