package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;
import org.xaltar.xallib.metrics.MetricsRegistry;

/**
 * Cache de lumière des particules : {@code Particle.getLightColor} (1.21.11) /
 * {@code getLightCoords} (26.1+) réutilise la valeur du bloc tant que le tick
 * client n'a pas été vidé. Le mixin vit dans la famille {@code particleLight}.
 */
public final class ParticleLightFeature implements Feature {
    public static final String KEY = "particleLight";
    private static final int CAPACITY = 4096;

    private final MetricsRegistry metrics;
    private final ParticleLightCache cache = new ParticleLightCache(CAPACITY);
    private volatile boolean active;

    public ParticleLightFeature(MetricsRegistry metrics) {
        this.metrics = metrics;
    }

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Cache the light colour looked up by every particle each tick";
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

    /** Cache actif, ou {@code null} quand la feature est éteinte. */
    public ParticleLightCache cache() {
        return active ? cache : null;
    }

    /** Appelé à chaque tick client par {@link org.xaltar.xaloptimizer.XalOptimizer}. */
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
