package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Ordre visuel rapide (famille {@code bidiFastPath}) : {@code FormattedBidiReorder.reorder}
 * construit un {@code Bidi} ICU (et un {@code SubStringSource}) pour chaque texte,
 * même en langue LTR sans aucun caractère de droite à gauche.
 */
public final class BidiFastPathFeature implements Feature {
    public static final String KEY = "bidiFastPath";

    private volatile boolean active;

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Skip ICU bidi reordering for left-to-right text";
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
