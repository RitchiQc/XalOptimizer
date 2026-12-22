package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Mesure de largeur du texte sans allocation (famille {@code textSplitter}) :
 * {@code StringSplitter.stringWidth(FormattedCharSequence)} réutilise un sink unique.
 */
public final class TextSplitterFeature implements Feature {
    public static final String KEY = "textSplitter";

    private volatile boolean active;

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Measure formatted text width without per-call allocations";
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
