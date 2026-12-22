package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Graphes F3 (famille {@code debugChart}) : chaque colonne du graphe FPS/ping est un
 * {@code fill} séparé (~240 par graphe et par frame) ; les colonnes adjacentes de
 * même hauteur et de même couleur sont fusionnées en un seul rectangle.
 */
public final class DebugChartFeature implements Feature {
    public static final String KEY = "debugChart";

    private volatile boolean active;

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Merge adjacent F3 chart bars into a single rectangle";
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
