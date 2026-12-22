package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;
import org.xaltar.xallib.metrics.MetricsRegistry;

/**
 * Cache de luminosité par bloc (famille {@code blockLight}) : toutes les lectures
 * {@code getBrightness(LightLayer, BlockPos)} d'un même tick sont mémorisées
 * (position + couche de lumière), puis vidées au tick client suivant.
 */
public final class BlockLightFeature implements Feature {
    public static final String KEY = "blockLight";
    private static final int CAPACITY = 8192;

    private final MetricsRegistry metrics;
    private final LightValueCache cache = new LightValueCache(CAPACITY);
    private volatile boolean active;

    public BlockLightFeature(MetricsRegistry metrics) {
        this.metrics = metrics;
    }

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Cache per-block brightness lookups for one client tick";
    }

    @Override
    public void enable() {
        active = true;
        cache.clear();
    }

    @Override
    public void disable() {
        active = false;
        cache.clear();
    }

    public LightValueCache cache() {
        return active ? cache : null;
    }

    public void onClientTick() {
        if (active) {
            cache.clear();
            metrics.recordCall(KEY);
        }
    }

    public boolean active() {
        return active;
    }
}
