package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Modèles (famille {@code models}) : {@code ModelPart.translateAndRotate} alloue un
 * {@code Quaternionf} par partie et par frame dès que sa rotation est non nulle.
 */
public final class ModelsFeature implements Feature {
    public static final String KEY = "models";

    private volatile boolean active;

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Reuse the model part rotation quaternion instead of allocating one";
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
