package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Chunks (famille {@code chunks}) : {@code VisGraph.floodFill} recréait un
 * {@code EnumSet} et un {@code IntArrayFIFOQueue} à chaque remplissage (jusqu'à six
 * par section et par reconstruction de maillage).
 */
public final class ChunksFeature implements Feature {
    public static final String KEY = "chunks";

    private volatile boolean active;

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Reuse visibility graph scratch set and queue";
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
