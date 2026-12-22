package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Supprime le {@code Thread.yield()} qui précède le {@code parkNanos(100 µs)} de
 * {@code BlockableEventLoop.waitForTasks} (famille {@code yieldSkip}).
 */
public final class YieldSkipFeature implements Feature {
    public static final String KEY = "yieldSkip";

    private volatile boolean active;

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Drop the useless Thread.yield before the 100us task park";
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
}
