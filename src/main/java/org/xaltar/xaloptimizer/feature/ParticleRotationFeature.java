package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Rotation des particules (famille {@code particleRotation}) :
 * {@code SingleQuadParticle.extract} alloue un {@code new Quaternionf()} par
 * particule et par frame pour calculer l'orientation face caméra.
 */
public final class ParticleRotationFeature implements Feature {
    public static final String KEY = "particleRotation";

    private volatile boolean active;

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Reuse the camera-facing rotation quaternion of quad particles";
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
