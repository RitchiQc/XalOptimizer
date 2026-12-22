package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Block entities (famille {@code blockEntities}) :
 * {@code BlockEntityRenderer.shouldRender} alloue un {@code Vec3.atCenterOf(...)} par
 * block entity et par frame ; la distance est calculée sans allocation.
 */
public final class BlockEntitiesFeature implements Feature {
    public static final String KEY = "blockEntities";

    private volatile boolean active;

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Block entity view-distance check without allocating a Vec3";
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
