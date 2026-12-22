package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Palette de carte (famille {@code mapColor}) : {@code MapColor.getColorFromPackedId}
 * décode l'identifiant compact (matériau + luminosité) puis applique
 * {@code ARGB.opaque} + {@code ARGB.scaleRGB} — appelé une fois par pixel lors de la
 * mise à jour d'une carte.
 */
public final class MapColorFeature implements Feature {
    public static final String KEY = "mapColor";

    private final PackedColorTable table = new PackedColorTable();
    private volatile boolean active;

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Tabulate packed map colours instead of recomputing ARGB per pixel";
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

    public PackedColorTable table() {
        return active ? table : null;
    }
}
