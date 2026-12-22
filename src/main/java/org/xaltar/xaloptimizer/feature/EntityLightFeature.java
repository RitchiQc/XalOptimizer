package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;
import org.xaltar.xallib.metrics.MetricsRegistry;

/**
 * Cache de lumière des entités (famille {@code entityLight}) : le cube de lumière
 * packé ({@code EntityRenderer.getPackedLightCoords}) est mémorisé par entité et
 * vidé à chaque tick client. La lumière ne change pas au sein d'un même tick.
 */
public final class EntityLightFeature implements Feature {
    public static final String KEY = "entityLight";
    private static final int CAPACITY = 1024;

    private final MetricsRegistry metrics;
    private final LightValueCache cache = new LightValueCache(CAPACITY);
    private volatile boolean active;

    public EntityLightFeature(MetricsRegistry metrics) {
        this.metrics = metrics;
    }

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Cache the packed light of entities for one client tick";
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
