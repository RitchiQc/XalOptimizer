package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Texte préparé (famille {@code preparedText}) : {@code Font.prepareText} reconstruit
 * les glyphes à chaque frame pour chaque texte ; le résultat est mémorisé par
 * (séquence, position, couleurs) et les chaînes dessinées gardent une séquence
 * d'ordre visuel stable ({@link VisualOrderCache}).
 */
public final class PreparedTextFeature implements Feature {
    public static final String KEY = "preparedText";
    private static final int SEQUENCE_CAPACITY = 4096;
    private static final int STRING_CAPACITY = 512;
    private static final int VISUAL_ORDER_CAPACITY = 1024;

    private final PreparedTextCache<Object> sequences = new PreparedTextCache<>(SEQUENCE_CAPACITY, true);
    private final PreparedTextCache<Object> strings = new PreparedTextCache<>(STRING_CAPACITY, false);
    private final VisualOrderCache visualOrder = new VisualOrderCache(VISUAL_ORDER_CAPACITY);
    private volatile boolean active;

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Reuse prepared text between frames instead of rebuilding glyphs";
    }

    @Override
    public void enable() {
        active = true;
    }

    @Override
    public void disable() {
        active = false;
        invalidate();
    }

    public boolean active() {
        return active;
    }

    public PreparedTextCache<Object> sequenceCache() {
        return active ? sequences : null;
    }

    public PreparedTextCache<Object> stringCache() {
        return active ? strings : null;
    }

    public VisualOrderCache visualOrderCache() {
        return active ? visualOrder : null;
    }

    public void invalidate() {
        sequences.clear();
        strings.clear();
        visualOrder.clear();
    }
}
